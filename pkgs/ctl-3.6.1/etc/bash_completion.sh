#
# BASH shell tab completion for CTL's "ctl" and "ctl-project" commands
#
# Source this file from your login shell. 
#
# @author: <a href="mailto:alex@controltier.com">alex@controltier.com</a>
# @version: $Revision: 1931 $

[ -n "${CTL_BASE}" -a -d "${CTL_BASE}" ] && export _ctl_projectdir=$(awk -F= '/framework.projects.dir/ {print $2}' \
	${CTL_BASE}/etc/framework.properties)
[ -n "${CTL_BASE}" -a -d "${CTL_BASE}" ] && export _ctl_fwk_modulesdir=$(awk -F= '/framework.modules.dir/ {print $2}' \
	${CTL_BASE}/etc/framework.properties)

# list all the child directory names in specified parent 
_listdirnames()
{
    local dirs dir
    [ -d "$1" ] && dir=$1 || { return 1 ; }
    for d in $(echo ${dir}/*) 
    do 
	[ -d "$d" ] && dirs="$dirs $(basename $d)"
    done
    echo $dirs
}

# check if item is in the list
_lexists()
{
    local  item="$1" list="$2"
    for e in $(eval echo $list)
    do
	[ "${item}" = "${e}" ] && return 0
    done
    return 1	
}
# remove the item from the list
_lremove() 
{
    local list item retlist
    list=$2 item=$1 retlist=""
    for e in $(eval echo $list)
    do
	    [ "$e" = "$item" ] || {
		retlist="$retlist $e"
	    }
    done
    echo $retlist
}
# subtract the items in list2 from list1
_lsubtract() 
{
    local list1="$1" list2="$2" retlist=""
    for item in $(eval echo $list1)
    do
	_lexists $item "$list2" || {
	   retlist="$retlist $item"
	}
    done
    echo $retlist    
}
# list all the commands for the type, including inherited commands
_ctlListCommands()
{
    local  modulesdir type found
    modulesdir=$1 type=$2 found="" 
    for supmod in $(_ctlListSuperModules ${modulesdir} ${type})
        do
        local founddir
        founddir=""
        [ -d ${modulesdir}/${supmod} -a -r ${modulesdir}/${supmod}/module.properties ] && {
        	founddir="${modulesdir}"
        }
        [ -z "${founddir}" -a -d ${_ctl_fwk_modulesdir}/${supmod} -a -r ${_ctl_fwk_modulesdir}/${supmod}/module.properties ] && {
        	founddir="${_ctl_fwk_modulesdir}"
        }

        [ -r ${founddir}/${supmod}/module.properties ] && {
	        found="$found $(awk -F= '/^module.commands[^\.]/ {print $2}' ${founddir}/${supmod}/module.properties|sed 's/,/ /g')"
	    }
    done
    echo $found
}
#list all super modules for a module, include the original module name
_ctlListSuperModules()
{
    local module modulesdir supers supermod temp founddir
    modulesdir=$1 module=$2 supers="" supermod="" temp="" founddir=""
    [ ${module} = "Module" -o -z "${module}" ] && {
        echo "Module"
        return
    }
    [ -d ${modulesdir}/${module} -a -r ${modulesdir}/${module}/module.properties ] && {
    	founddir="${modulesdir}"
    }
    [ -z "${founddir}" -a -d ${_ctl_fwk_modulesdir}/${module} -a -r ${_ctl_fwk_modulesdir}/${module}/module.properties ] && {
    	founddir="${_ctl_fwk_modulesdir}"
    }
    [ -d ${founddir}/${module} -a -r ${founddir}/${module}/module.properties ] && {
        supermod=$(awk -F= '/^module.supermodules=/ {print $2}' ${founddir}/${module}/module.properties )
        supers=$(_ctlListSuperModules ${modulesdir} ${supermod})
    }
    echo "${module} ${supers}"
}
# list all the static commands for the module, including inherited commands
_ctlListStaticCommands()
{
    local  modulesdir type found supers supmod
    modulesdir=$1 type=$2 found="" supers=""
    for supmod in $(_ctlListSuperModules ${modulesdir} ${type})
    do
        local founddir
        founddir=""
        [ -r ${modulesdir}/${supmod}/commands.properties ] && {
            founddir=${modulesdir}
        }
        [ -z "${founddir}" -a -r ${_ctl_fwk_modulesdir}/${supmod}/commands.properties ] && {
            founddir=${_ctl_fwk_modulesdir}
        }
        [ -r ${founddir}/${supmod}/commands.properties ] && {
            found="$found $(awk -F. '/^command.[^\.]+.is-static=\s*true/ {print $2}' ${founddir}/${supmod}/commands.properties| sort -u)"
        }
    done
    echo $found
}
# find the nearest ancestor to implement the given command starting at a given module
_ctlFindCommandImpl()
{
    local  modulesdir type command supmod
    modulesdir=$1 type=$2 command=$3
    for supmod in $(_ctlListSuperModules ${modulesdir} ${type})
    do
        local founddir
        founddir=""
        [  -d ${modulesdir}/${supmod} -a -r ${modulesdir}/${supmod}/module.properties ] && {
            founddir="${modulesdir}"
        }
        [ -z "$founddir" -a -d ${_ctl_fwk_modulesdir}/${supmod} -a -r ${_ctl_fwk_modulesdir}/${supmod}/module.properties ] && {
            founddir="${_ctl_fwk_modulesdir}"
        }

        [ -d ${founddir}/${supmod} -a -r ${founddir}/${supmod}/module.properties ] && {
	        for cmd in $(awk -F= '/^module.commands[^\.]/ {print $2}' ${founddir}/${supmod}/module.properties|sed 's/,/ /g')
	        do
	            [ "$cmd" = "$command" ] && {
	                echo "$supmod"
	                return 0
	            }
	        done
        }
    done
}
# List all the registered options for the command
_ctlListOpts() 
{
    local modulesdir type command options founddir
    modulesdir=$1 type=$2 command=$3 options="" founddir=""

    [ -r ${modulesdir}/${type}/commands.properties ] && {
    	founddir="${modulesdir}"
    }
    [ -z "${founddir}" -a -r ${_ctl_fwk_modulesdir}/${type}/commands.properties ] && {
    	founddir="${_ctl_fwk_modulesdir}"
    }
    [ -r ${founddir}/${type}/commands.properties ] && {
        for o in $(awk -F. "/command.${command}.opts.[a-z]*/ {print \$4}" \
            ${founddir}/${type}/commands.properties |sort -u)
        do
            options="$options -${o}"
        done
    }
    echo $options
}
# get the default for the specified option
_ctlGetOptsDefault()
{
    local opt type command modulesdir founddir
    modulesdir=$1 type=$2 command=$3 opt=$4
    [ -r ${modulesdir}/${type}/commands.properties ] && {
    	founddir=${modulesdir}
    }
    [ -z "${founddir}" -a -r ${_ctl_fwk_modulesdir}/${type}/commands.properties ] && {
    	founddir=${_ctl_fwk_modulesdir}
    }
    [ -r ${founddir}/${type}/commands.properties ] && {
	awk -F= "/^command.${command}.opts.${opt##*-}.defaultValue/ {print \$2}" \
	    ${founddir}/${type}/commands.properties |sed 's/\$/\\$/g'
    }
}
# check if option takes an argument
_ctlHasOptsArgument()
{
    local opt type command modulesdir founddir
    modulesdir=$1 type=$2 command=$3 opt=$4
    [ -r ${modulesdir}/${type}/commands.properties ] && {
    	founddir=${modulesdir}
    }
    [ -z "${founddir}" -a -r ${_ctl_fwk_modulesdir}/${type}/commands.properties ] && {
    	founddir=${_ctl_fwk_modulesdir}
    }
    [ -r ${founddir}/${type}/commands.properties ] && {
	local val
	val=$(awk -F= "/command.${command}.opts.${opt##*-}.arguments/ {print \$2}" \
	    ${founddir}/${type}/commands.properties)
	[ "$val" = "true" ] && return 0
    }
    return 1
}

# program completion for the 'ctl' command.
_ctl() 
{
    [ -z "${CTL_BASE}" -o ! \( -d "${CTL_BASE}" \) ] && { 
	return 0 ; 
    }
    local cur prev context comp_line opts_project opts_type opts_object opts_command opts_module opts_args OPT projects projectsmodulesdir
    COMPREPLY=()
    cur="${COMP_WORDS[COMP_CWORD]}"
    prev="${COMP_WORDS[COMP_CWORD-1]}"
    comp_line=$COMP_LINE
    context=()
    eval set $COMP_LINE
    shift; # shift once to drop the "ctl" from the argline
    while [ "$#" -gt 0 ]; do
	OPT="$1"
	case "$OPT" in
            -p)	[ -n "$2" ] && { context[0]="$2" ; shift ; } 
		;;
            -t)	[ -n "$2" ] && { context[1]="$2" ; context[2]=""; shift ; }
		;;
            -m)	[ -n "$2" ] && { context[1]=""; context[2]="$2"; context[3]="" ; shift ; }
		;;
            -r|-o)	[ -n "$2" ] && { context[3]="$2" ; shift ; } 
		;;
            -c) [ -n "$2" ] && { context[4]="$2" ; shift ; } 
		;;
	    --) [ -n "$2" ] && { context[5]="$2" ; shift ; }
		;;
	    *)	break
		;;
	esac
	shift
    done
    # If just the "ctl" command was typed, offer the first clopt
    [ ${#context[@]} -lt 1  -a ${prev} != "-p" ] && {
	COMPREPLY=( "-p" )
	return 0
    }

    # Initialize context elements to later determine context level

    # 1. check to see if an existing project was specified
    [ ${#context[@]} -gt 0 -a -n "${context[0]}" ] && {
	[ -d ${_ctl_projectdir}/${context[0]} ] && {
	    opts_project=${context[0]}
		projectsmodulesdir="$(awk -F= '/modules.dir/ {print $2}' ${CTL_BASE}/projects/${opts_project}/etc/modules.properties)"
	}
    }
    # 2. check to see if an existing type was specified
    [ ${#context[@]} -gt 1 -a -n "$opts_project" -a -n "${context[1]}" ] && {
	[ -n "${context[1]}" -a -d ${_ctl_projectdir}/${opts_project}/resources/${context[1]} ] && {	
	    	[ -d ${projectsmodulesdir}/${context[1]} -o -d ${_ctl_fwk_modulesdir}/${context[1]} ] && {
				opts_type=${context[1]}
	    	}
	    }
    }
    # 2.1 check to see if an existing module was specified
    [ ${#context[@]} -gt 2 -a -n "$opts_project" -a -n "${context[2]}" ] && {
		[ -d ${projectsmodulesdir}/${context[2]} -o -d ${_ctl_fwk_modulesdir}/${context[2]} ] && {
	    	opts_module=${context[2]}
	    }
    }
    # 3. check to see if an existing object was specified
    [ ${#context[@]} -gt 3 -a -n "$opts_type" ] && {
	[ -d ${_ctl_projectdir}/${opts_project}/resources/$opts_type/${context[3]} ] && opts_object=${context[3]}
    }
    # 4. check to see if an existing command was specified
    [ ${#context[@]} -gt 4 -a -n "$opts_object" -a -n "$opts_type" ] && {
	_lexists ${context[4]} "$(_ctlListCommands ${projectsmodulesdir} ${opts_type})"  && opts_command=${context[4]}
    }
    # 4.1 check to see if an existing command was specified for a module
    [ ${#context[@]} -gt 4 -a -n "$opts_module" ] && {
	_lexists ${context[4]} "$(_ctlListStaticCommands ${projectsmodulesdir} ${opts_module})"  && opts_command=${context[4]}
    }
    # 5. check to see if a command arg was specified
    [ ${#context[@]} -gt 5 -a -n "$opts_command" ] && {
	opts_args=${context[5]}
    }    
    # List information pertaining to current context level. 
    # Context-level ordering goes from most qualified to least (ie, command,object,type,project,empty)
    #echo "[$opts_project, $opts_module, $opts_type, $opts_object, $opts_command]"

    # Command context but no "--". List it
    [ -n "$opts_command" -a "$prev" != "--" -a -z "$opts_args" ] && {
	COMPREPLY=( $(compgen -W "--" -- ${cur}) )
    	return 0
    }
    # Command context: List command-specific args for a type context
    [ -n "$opts_command" -a "$prev" == "--" -a -n "$opts_type" -a -n "$opts_object" ] && {
        local foundmod
        foundmod=$(_ctlFindCommandImpl ${projectsmodulesdir} ${opts_type} ${opts_command})
        [ -n "$foundmod" ] && {
            COMPREPLY=( $(compgen -W "$(_ctlListOpts ${projectsmodulesdir} ${foundmod} ${opts_command})" -- ${cur}) )
            return 0
    	}
    }
    # Command context: List command-specific args for a module context
    [ -n "$opts_command" -a "$prev" == "--" -a -n "$opts_module" ] && {
        local foundmod
        foundmod=$(_ctlFindCommandImpl ${projectsmodulesdir} ${opts_module} ${opts_command})
        [ -n "$foundmod" ] && {
            COMPREPLY=( $(compgen -W "$(_ctlListOpts ${projectsmodulesdir} ${foundmod} ${opts_command})" -- ${cur}) )
            return 0
    	}
    }
    # Arg context: Process the command-specific arg(s)
	[ -n "$opts_args" ] && {
		local mod_ctx foundmod
        [ -n "$opts_type" -a -n "$opts_object" ] && {
           mod_ctx=$opts_type
        }
        [ -z "$mod_ctx" -a -n "$opts_module" ] && {
           mod_ctx=$opts_module
        }
        [ -n "$mod_ctx" ] && {
            foundmod=$(_ctlFindCommandImpl ${projectsmodulesdir} ${mod_ctx} ${opts_command})
            # check if current option takes an argument, and that prev matches -.*
            echo $prev | grep -q '^\-[^-].*' && $(_ctlHasOptsArgument ${projectsmodulesdir} ${foundmod} ${opts_command} ${prev}) && {
                local default
                default=$(_ctlGetOptsDefault ${projectsmodulesdir} ${foundmod} ${opts_command} ${prev})
                [ -n "$default" ] && {
                    COMPREPLY=( $(compgen -W "$default" -- ${cur}) )
                    return 0
                }  
                [ -z "$default" ] && {
                    echo $prev | egrep -q '^\-file.*|^\-out.*|^\-.*?file$|^\-xml.*' && {
                        # use filename completion in these cases
                	    COMPREPLY=( $(compgen -o filenames -A file -- ${cur}) )
                	}
                	return 0
            	}
        	} || {
        	 	# present the other options but filter out the previously used ones
            	usedargs=
	            for arg in ${comp_line##*--}
    	        do
        	        echo $arg | grep -q '\-[^-]*' && usedargs="$usedargs ${arg}"
            	done

                [ -n "$foundmod" ] && {
                    remaningargs=$(_lsubtract "$(_ctlListOpts ${projectsmodulesdir} ${foundmod} ${opts_command})" "$usedargs")
                    COMPREPLY=( $(compgen -W "$remaningargs" -- ${cur}) )
    	        }
        	}
		}
		return 0
	}
	

    # Object context: list commands after the -c
    [ -n "$opts_object" -a "$prev" = "-c" ] && {
        COMPREPLY=( $(compgen -W "$(_ctlListCommands ${projectsmodulesdir} ${opts_type})" -- ${cur}) )
        return 0
    }
    # Object context but no "-c" flag yet. Offer it.
    [ -n "$opts_object" -a "$prev" != "-c" -a -z "$opts_command" ] && {
	COMPREPLY=( $(compgen -W "-c" -- ${cur}) )
	return 0
    }
    
    # Module context: list commands after the -c
    [ -n "$opts_module" -a "$prev" = "-c" ] && {
        COMPREPLY=( $(compgen -W "$(_ctlListStaticCommands ${projectsmodulesdir} ${opts_module})" -- ${cur}) )
        return 0
    }
    # Module context but no "-c" flag yet. Offer it.
    [ -n "$opts_module" -a "$prev" != "-c" -a -z "$opts_command" ] && {
	COMPREPLY=( $(compgen -W "-c" -- ${cur}) )
	return 0
    }
    
    # Type context: list resources after the -r
    [ -n "$opts_type" -a "$prev" = "-r" ] && {
	objects=$(_listdirnames ${_ctl_projectdir}/$opts_project/resources/$opts_type)   
        COMPREPLY=( $(compgen -W "$objects" -- ${cur}) )
        return 0
    }
    # Type context: no -o yet, offer it.
    [ -n "$opts_type" -a "$prev" != "-r" ] && {
        COMPREPLY=( $(compgen -W "-r" -- ${cur}) )
        return 0
    }
    # Depot context: list modules after the -m
    [ -n "$opts_project" -a "$prev" = "-m" ] && {
	types=$(_listdirnames ${_ctl_projectdir}/$opts_project/modules ) 
	types2=$(_listdirnames ${_ctl_fwk_modulesdir} ) 
	types="$types $types2"
        COMPREPLY=( $(compgen -W "$types" -- ${cur}) )
        return 0
    }
    # Depot context: list types after the -t
    [ -n "$opts_project" -a "$prev" = "-t" ] && {
	types=$(_listdirnames ${_ctl_projectdir}/$opts_project/resources)
        COMPREPLY=( $(compgen -W "$types" -- ${cur}) )
        return 0
    }
    # Depot context but no "-t" flag yet. Offer it.
    [ -n "$opts_project" -a -z "$opts_module" -a -z "$opts_type" -a "$prev" != "-t" -a "$prev" != "-m" ] && {
        COMPREPLY=( $(compgen -W "-t -m" -- ${cur}) )
        return 0
    }
    # Empty context: list projects
    [ -z "$opts_project" ]  && {
	projects=$(_listdirnames $_ctl_projectdir)
        COMPREPLY=( $(compgen -W "$projects" -- ${cur}) )
        return 0
    }    
}
# register the _ctl completion function
complete -F _ctl ctl

#
# program completion for the 'ctl-project' command
#
_ctlproject()
{
    [ -z "${CTL_BASE}" -o ! \( -d "${CTL_BASE}" \) ] && { 
	return 0 ; 
    }
    local cur prev context comp_line opts_project opts_type opts_object opts_command OPT
    COMPREPLY=()
    cur="${COMP_WORDS[COMP_CWORD]}"
    prev="${COMP_WORDS[COMP_CWORD-1]}"
    comp_line=$COMP_LINE
    context=()
    eval set $COMP_LINE
    shift; # shift once to drop the "ctl-project" from the argline
    while [ "$#" -gt 0 ]; do
	OPT="$1"
	case "$OPT" in
            -p)	[ -n "$2" ] && { context[0]="$2" ; shift ; } 
		;;
            -a)	[ -n "$2" ] && { context[1]="$2" ; shift ; } 
		;;
	    *)	break
		;;
	esac
	shift
    done
    [ ${#context[@]} -gt 0 ] && {
	[ -d ${_ctl_projectdir}/${context[0]} ] && opts_project=${context[0]}
    }
    [ ${#context[@]} -gt 1 ] && {
	[ ${context[1]} = "create" -o ${context[1]} = "install" ] && opts_action=${context[1]}
    }

    # If just the "ctl-project" command was typed, offer the first clopt
    [ -z "${opts_project}" -a ${prev} != "-p" ] && {
	COMPREPLY=( "-p" )
	return 0
    }
    [ -n "${opts_action}" ] && {
	# nothing else to offer
	return 0
    }
    # offer the action names
    [ -n "${opts_project}"  -a "$prev" = "-a" ] && {
	COMPREPLY=( $(compgen -W "create install purge remove" -- ${cur}) )
	return 0
    }
    [ -n "${opts_project}"  -a "$prev" != "-a" ] && {
	COMPREPLY=( $(compgen -W "-a" -- ${cur}) )
	return 0
    }
    [ ${prev} = "-p" ] && {
	COMPREPLY=( $(compgen -W "$(_listdirnames $_ctl_projectdir)" -- ${cur}) )
	return 0
    }

}
# register the completion function
complete -F _ctlproject ctl-project

#
# program completion for the 'ctl-exec' command
#
_ctlexec()
{
    [ -z "${CTL_BASE}" -o ! \( -d "${CTL_BASE}" \) ] && { 
	return 0 ; 
    }
    local cur prev context comp_line opts_project opts_script opts_command OPT
    COMPREPLY=()
    cur="${COMP_WORDS[COMP_CWORD]}"
    prev="${COMP_WORDS[COMP_CWORD-1]}"
    comp_line=$COMP_LINE
    context=()
    eval set $COMP_LINE
    shift; # shift once to drop the "ctl-project" from the argline
    while [ "$#" -gt 0 ]; do
	OPT="$1"
	case "$OPT" in
            -p)	[ -n "$2" ] && { context[0]="$2" ; shift ; } 
		;;
	    -s) [ -n "$2" ] && { opts_script="$2" ; shift ; }
		;;
	    --) [ -n "$2" ] && { opts_command="$2" ; shift ; }
		;;
	    *)	break
		;;
	esac
	shift
    done
    [ ${#context[@]} -gt 0 ] && {
	[ -d ${_ctl_projectdir}/${context[0]} ] && opts_project=${context[0]}
    }

    # If just the "ctl-exec" command was typed, offer the first clopt
    [ -z "${opts_project}" -a ${prev} != "-p" ] && {
	COMPREPLY=( "-p" )
	return 0
    }
    [ ${prev} = "-p" ] && {
	COMPREPLY=( $(compgen -W "$(_listdirnames $_ctl_projectdir)" -- ${cur}) )
	return 0
    }

    # Depot context but no execution flag yet. Offer it.
    [ -n "$opts_project" -a -z "$opts_script" -a -z "$opts_command" -a "$prev" != "-s" -a "$prev" != "--" ] && {
        COMPREPLY=( $(compgen -W "-s --" -- ${cur}) )
        return 0
    }

    [ ${prev} = "-s" ] && {
        # use filename completion in this case
        COMPREPLY=( $(compgen -o filenames -A file -- ${cur}) )
    }
}
# register the completion function
complete -F _ctlexec ctl-exec

