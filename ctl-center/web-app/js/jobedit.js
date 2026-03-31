/*
 * Copyright 2010 ControlTier Software, Inc. (http://controltier.org)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *        http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */


function showError(message) {
    $("editerror").innerHTML += message;
    $("editerror").show();
}
function commandSelected(cmdname, elem, tbl) {
    if (!cmdname || cmdname == '') {
        return;
    }
    if ($(elem)) {
        showRowSelected(elem, tbl, 'command_entry');
    }
    optionSelectClear();
    $('schedEditCommandName').value = cmdname;
    var project = $('schedEditFrameworkProject').value;
    var type = $('schedEditTypeName').value;
    var obj = $('schedEditObjName').value;
    loadCommandOptions(project, type, obj, cmdname, 'optionSelect');
}
function loadCommandOptions(project, type, obj, cmdname, target) {
    $(target).innerHTML = '<img src="' + appLinks.iconSpinner + '" alt=""/> Loading...';
    new Ajax.Updater(
        target,
        ctlinks.frameworkRenderCommandOptions, {
        parameters: "project=" + project + "&type=" + type + "&name=" + obj + "&command=" + cmdname
            + "&selectedargstring=" + encodeURIComponent(selArgs),
        onSuccess: function(transport) {
            $(target).show();
        },
        onFailure: function() {
            $(target).hide();
            showError("Error performing request: renderCommandOptions for [" + project + "," + type + "," + obj + ","
                + cmdname + "]");
        }
    });
}
function showRowSelected(elem, tbl, classname) {
    var elems = document.getElementsByClassName(classname, tbl);
    for (var i = 0 ; i < elems.length ; i++) {
        var e = elems[i];
        $(e).removeClassName('selected');
    }
    if (elem && $(elem)) {
        $(elem).addClassName('selected');
    }
}
function objectSelected(objname, type, elem, tbl) {
    if (!objname || objname == '') {
        return;
    }
    showRowSelected(elem, tbl, 'object_entry');
    showRowSelected(null, tbl, 'module_entry');
    commandSelectClear();
    $('schedEditObjName').value = objname;
    $('schedEditTypeName').value = type;

    var project = $('schedEditFrameworkProject').value;
    loadObjectCommands(project, type, false, 'commandSelect');
}
function moduleSelected(type, elem, tbl) {
    if (!type || type == '') {
        return;
    }
    showRowSelected(null, tbl, 'object_entry');
    showRowSelected(elem, tbl, 'module_entry');
    commandSelectClear();
    $('schedEditObjName').value = '';
    selObj = '';
    $('schedEditTypeName').value = type;

    var project = $('schedEditFrameworkProject').value;
    loadObjectCommands(project, type, true, 'commandSelect');
}
function loadObjectCommands(project, type, isstat, target) {
    $(target).innerHTML = '<div style="padding:5px"><img src="' + appLinks.iconSpinner + '" alt=""/> Loading...</div>';
    new Ajax.Updater(
        target,
        ctlinks.frameworkListCommands, {
        parameters: "project=" + project + "&type=" + type + "&selectedcommand=" + selCommand + "&staticonly=" + (isstat
            ? "true" : "false"),
        onSuccess: function(transport) {
            $(target).show();
        },
        onFailure: function() {
            $(target).hide();
            showError("Error performing request: listCommands for [" + project + "," + type + "]");
        }
    });

}
function objectSelectClear() {
    $('objectSelect').innerHTML = '<div class="info note" style="padding:5px;">Choose a project</div>';

    $('schedEditObjName').value = '';
    $('schedEditTypeName').value = '';
    selObj = '';
    selType = '';
    commandSelectClear();
}
function commandSelectClear() {
    $('commandSelect').innerHTML = '<div class="info note" style="padding:5px;">Choose an object</div>';
    $('schedEditCommandName').value = '';
    selCommand = '';
    optionSelectClear();
}
function optionSelectClear() {
    $('optionSelect').innerHTML = '<span class="info note">Choose a command</span>';
    selArgs = '';
}
function projectSelected(project) {
    objectSelectClear();
    if (!project || project == '') {
        selFrameworkProject = '';
        return;
    }
    selFrameworkProject = project;
    loadFrameworkResourceInstances(project, 'objectSelect', selObj, selType);
}
function testScriptAuth(project) {
    if (!project) {
        selFrameworkProject = '';
        return;
    }
    selFrameworkProject = project;
    loadFrameworkResourceInstances(project, 'objectSelect', selObj, selType);
    new Ajax.Request(
        ctlinks.frameworkTestScriptAuth, {
        parameters: "project=" + project,
        onSuccess: function(transport) {
            var data = transport.responseText;
            var orig = data;
            if (typeof(data) == "string") {
                eval("data=" + data);
                prepJobType(data);
            }
        },
        onFailure: function() {
            showError("Error performing request: testScriptAuth for [" + project + "]");
        }
    });
}
function prepJobType(data) {
    if (data.authorized) {
        $('scriptAuthWarn').hide();
    } else {
        $('scriptAuthWarn').show();
    }
}
function loadFrameworkResourceInstances(project, target, objSel, typeSel) {
    $(target).innerHTML = '<div style="padding:5px"><img src="' + appLinks.iconSpinner + '" alt=""/> Loading...</div>';
    new Ajax.Updater(
        target,
        ctlinks.frameworkListFrameworkResourceInstancesFragment, {
        parameters: "project=" + project + "&selectedname=" + objSel + "&selectedtype=" + typeSel,
        onSuccess: function(transport) {
            $(target).show();
        }

    });
}
function addFilter(name, isinclude, label) {
    var prefix = (isinclude ? 'Include' : 'Exclude');
    if ($('nodeFilter' + prefix + name)) {
        $('nodeFilter' + prefix + name).show();
        if ($('filterAdd' + prefix + name)) {
            $('filterAdd' + prefix + name).hide();
        }
        return;
    }
}

function setFilter(name, isinclude, value) {
    var prefix = (isinclude ? 'Include' : 'Exclude');
    if ($('schedJobNode' + prefix + name)) {
        $('schedJobNode' + prefix + name).setValue(value);
        _matchNodes();
    }
}
function removeFilter(name, isinclude) {
    var prefix = (isinclude ? 'Include' : 'Exclude');
    if ($('nodeFilter' + prefix + name)) {
        $('nodeFilter' + prefix + name).hide();
        if ($('schedJobNode' + prefix + name)) {
            $('schedJobNode' + prefix + name).setValue('');
            if ($('filterAdd' + prefix + name)) {
                $('filterAdd' + prefix + name).show();
            }
            _matchNodes();
            return;
        }
    }
}

function _objlist_showObjects(paren) {
    var elem = $(paren);
    elem.down('span.objlist_showObjects_link').addClassName('selected');
    elem.down('span.objlist_showModules_link').removeClassName('selected');
    $$('div.formRemoteList tr.object_entry').each(Element.show);
    $$('div.formRemoteList tr.module_entry.has_object').each(Element.show);
    $$('div.formRemoteList tr.module_entry.no_object').each(Element.hide);
}
function _objlist_showModules(paren) {
    var elem = $(paren);
    elem.down('span.objlist_showModules_link').addClassName('selected');
    elem.down('span.objlist_showObjects_link').removeClassName('selected');
    $$('div.formRemoteList tr.object_entry').each(Element.hide);
    $$('div.formRemoteList tr.module_entry.has_object').each(Element.hide);
    $$('div.formRemoteList tr.module_entry.no_object').each(Element.show);
}
function schedEditOnload() {

    if (selFrameworkProject != '') {
        testScriptAuth(selFrameworkProject);
        if (selType != '') {
            loadObjectCommands(selFrameworkProject, selType, selObj == '' ? true : false, 'commandSelect');
            if (selCommand != '') {
                loadCommandOptions(selFrameworkProject, selType, selObj, selCommand, 'optionSelect');
            }
        }
    }
}

/** Nodeset matching */
var mnodetimer = null;
function _formUpdateMatchedNodes() {
    var project = $('schedEditFrameworkProject').value;
    if (!project) {
        $('mnodeswait').hide();
        return;
    }
    var params = {project:project,embedded:true,declarenone:true,defaultLocalNode:true};
    for (var i in node_filter_keys) {
        var key = node_filter_keys[i];
        if ($('schedJobNodeInclude' + key) && $F('schedJobNodeInclude' + key)) {
            params['nodeInclude' + key] = $F('schedJobNodeInclude' + key);
        }
        if ($('schedJobNodeExclude' + key) && $F('schedJobNodeExclude' + key)) {
            params['nodeExclude' + key] = $F('schedJobNodeExclude' + key);
        }
    }
    if ($('nodeExcludePrecedenceTrue').checked) {
        params['nodeExcludePrecedence'] = "true";
    } else {
        params['nodeExcludePrecedence'] = "false";
    }
    if ($('mnodeswait')) {
        $('mnodeswait').show();
        $('mnodeswait').loading("");
    }
    new Ajax.Updater('matchednodes', ctlinks.frameworkNodesFragment, {parameters:params,evalScripts:true,onSuccess:function(
        e) {
        $('mnodeswait').hide();
    }});
}
function _matchNodes() {
    if (mnodetimer) {
        clearTimeout(mnodetimer);
    }
    if ($('mnodeswait')) {
        $('mnodeswait').show();
        $('mnodeswait').loading("");
    }
    mnodetimer = setTimeout(_formUpdateMatchedNodes, 500);
}
function _matchNodesKeyPress(e) {
    if (!noenter(e)) {
        return false;
    }
    _matchNodes();
    return true;
}

/** end Nodeset matching */

/** begin defined command selector */

var CTCommands = Class.create({
    base:'',
    options:{ },
    /**
     * Create a CTCommands
     * @param base base element containing target elements
     */
    initialize: function(base, options) {
        this.base = $(base);
        this.options = Object.clone(options);
    },
    getObjectSelect:function() {
        return $(this.base).down('div.formRemoteList.objectSelect');
    },
    getCommandSelect:function() {
        return $(this.base).down('div.formRemoteList.commandSelect');
    },
    getOptionSelect:function() {
        return $(this.base).down('div.formRemoteList.optionSelect');
    },
    optionSelectClear: function() {
        this.getOptionSelect().innerHTML = '<span class="info note">Choose a command</span>';
        this.options.args = '';
    },
    commandSelectClear: function() {
        this.getCommandSelect().innerHTML =
        '<div class="info note" style="padding:5px;">Choose an object</div>';
        $('schedEditCommandName').value = '';
        this.options.command = '';
        this.optionSelectClear();
    },
    objectSelectClear: function() {
        var objsel = this.getObjectSelect();
        objsel.innerHTML = '<div class="info note" style="padding:5px;">Choose a project</div>';

        $('schedEditObjName').value = '';
        $('schedEditTypeName').value = '';
        this.options.object = '';
        this.options.type = '';
        this.commandSelectClear();
    },
    projectSelected: function(project) {
        this.objectSelectClear();
        if (!project || project == '') {
            this.options.project = '';
            return;
        }
        this.options.project = project;
        this.loadFrameworkResourceInstances();
    },
    loadFrameworkResourceInstances: function() {
        var target = this.getObjectSelect();
        $(target).innerHTML =
        '<div style="padding:5px"><img src="' + appLinks.iconSpinner + '" alt=""/> Loading...</div>';
        var params = {project:this.options.project,selectedname:this.options.object,selectedtype:this.options.type};
        var self = this;
        new Ajax.Updater(
            target,
            ctlinks.frameworkListFrameworkResourceInstancesFragment, {
            parameters: params,
            onSuccess: function(transport) {
                $(target).show();
                $(target).innerHTML += params;
            },
            onComplete: function(transport) {
                if (transport.request.success()) {
                    //set up onclick handlers for each row
                    $(target).select('tr.module_entry.no_object').each(function(e) {
                        Event.observe(e, 'click', function(evt) {
                            self.moduleSelected(e.getAttribute('moduleName'), e, e.parent);
                        });
                    });
                    //set up onclick handlers for each row
                    $(target).select('tr.object_entry').each(function(e) {
                        Event.observe(e, 'click', function(evt) {
                            self.objectSelected(e.getAttribute('objectname'), e.getAttribute('typename'), e, e.parent);
                        });
                    });
                }
            }

        });
    },

    loadObjectCommands: function(isstat) {
        var target = this.getCommandSelect();
        $(target).innerHTML =
        '<div style="padding:5px"><img src="' + appLinks.iconSpinner + '" alt=""/> Loading...</div>';
        var params = {project:this.options.project,type:this.options.type,selectedcommand:this.options.command,staticonly:isstat
            ? 'true' : 'false'};
        var self = this;
        new Ajax.Updater(
            target,
            ctlinks.frameworkListCommands, {
            parameters: params,
            onSuccess: function(transport) {
                $(target).show();
            },
            onComplete: function(transport) {
                if (transport.request.success()) {
                    //set up onclick handlers for each row
                    $(target).select('tr.command_entry').each(function(e) {
                        Event.observe(e, 'click', function(evt) {
                            self.commandSelected(e.getAttribute('commandName'), e, e.parent);
                        });
                    });
                }
            },
            onFailure: function() {
                $(target).hide();
                showError("Error performing request: listCommands for [" + project + "," + type + "]");
            }
        });

    },

    objectSelected: function(objname, type, elem, tbl) {
        if (!objname || objname == '') {
            return;
        }
        this.options.object = objname;
        this.options.type = type;
        showRowSelected(elem, tbl, 'object_entry');
        showRowSelected(null, tbl, 'module_entry');
        this.commandSelectClear();
        $(this.base).down('input.schedEditObjName').value = objname;
        $(this.base).down('input.schedEditTypeName').value = type;

        this.loadObjectCommands(false);
    },
    moduleSelected: function(type, elem, tbl) {
        if (!type || type == '') {
            return;
        }
        this.options.object = '';
        this.options.type = type;
        showRowSelected(null, tbl, 'object_entry');
        showRowSelected(elem, tbl, 'module_entry');
        this.commandSelectClear();
        $(this.base).down('input.schedEditObjName').value = '';
        selObj = '';
        $(this.base).down('input.schedEditTypeName').value = type;

        this.loadObjectCommands(true);
    },
    loadCommandOptions: function() {
        var target = this.getOptionSelect();
        $(target).innerHTML = '<img src="' + appLinks.iconSpinner + '" alt=""/> Loading...';
        var params = {project:this.options.project,type:this.options.type,name:this.options.object,command:this.options.command,selectedargstring:this.options.args};
        new Ajax.Updater(
            target,
            ctlinks.frameworkRenderCommandOptions, {
            parameters: params,
            onSuccess: function(transport) {
                $(target).show();
            },
            onFailure: function() {
                $(target).hide();
                showError("Error performing request: renderCommandOptions for [" + project + "," + type + ","
                    + obj + "," + cmdname + "]");
            }
        });
    },
    commandSelected: function(cmdname, elem, tbl) {
        if (!cmdname || cmdname == '') {
            return;
        }
        if ($(elem)) {
            showRowSelected(elem, tbl, 'command_entry');
        }
        this.optionSelectClear();
        this.options.command = cmdname
        $(this.base).down('input.schedEditCommandName').value = cmdname;
        this.loadCommandOptions();
    },
    loadAll: function() {
        if (this.options.project != '') {
            //                    testScriptAuth(selFrameworkProject);
            this.loadFrameworkResourceInstances();
            if (this.options.type != '') {
                this.loadObjectCommands('' == this.options.object);
                if (this.options.command != '') {
                    this.loadCommandOptions();
                }
            }
        }
    }



});

var pageCTCommands;

function _pageSelectProject(project) {
    if (pageCTCommands) {
        pageCTCommands.projectSelected(project);
    }
}

/** end defined command selector */

/** begin wf edit code */


function _wfiedit(num) {
    var params = {num:num};
    if (curSEID) {
        params['scheduledExecutionId'] = curSEID;
    }
    new Ajax.Updater($('wfli_' + num),
        ctlinks.workflowEdit, {
        parameters: params,
        evalScripts:true,
        onSuccess: function(transport) {
            _hideWFItemControls();
        },
        onComplete: function(transport) {
            if (transport.request.success()) {

                $('wfli_' + num).select('input').each(function(elem) {
                    if (elem.type == 'text') {
                        elem.observe('keypress', noenter);
                    }
                });
            }
        }
    });
}

function _wfiview(num) {
    var params = {num:num,edit:true};
    if (curSEID) {
        params['scheduledExecutionId'] = curSEID;
    }
    new Ajax.Updater($('wfli_' + num),
        ctlinks.workflowRender, {
        parameters: params,
        evalScripts:true,
        onSuccess: function(transport) {
            _showWFItemControls();
        }
    });
}
function _wfisave(num, formelem) {
    var params = {num:num};
    if (curSEID) {
        params['scheduledExecutionId'] = curSEID;
    }
    new Ajax.Updater($('wfli_' + num),
        ctlinks.workflowSave, {
        parameters: Form.serialize(formelem),
        evalScripts: true,
        onComplete: function(transport) {
            if (transport.request.success()) {
                if (!$('wfli_' + num).down('div.wfitemEditForm')) {
                    _showWFItemControls();
                }
            }
        }
    });
}
var newitemli;
function _wfiaddnew(type) {
    var params = {newitemtype:type};
    if (curSEID) {
        params['scheduledExecutionId'] = curSEID;
    }
    $('wfnewitem').innerHTML = '';
    $('wfnewtypes').hide();
    _hideWFItemControls();
    var olist = $('workflowContent').down('ol');
    var litems = $$('#workflowContent ol li');
    var num = litems.length;
    newitemli = document.createElement('li');
    if (num % 2 == 1) {
        newitemli.addClassName('alternate');
    }
    newitemli.setAttribute('id', 'wfli_' + num);
    newitemli.setAttribute('wfitemNum', num);
    var createElement = document.createElement('div');
    createElement.setAttribute('id','wfivis_' + num);
    newitemli.appendChild(createElement);
    olist.appendChild(newitemli);
    new Ajax.Updater(createElement,
        ctlinks.workflowEdit, {
        parameters: params,
        evalScripts:true,
        onComplete: function(transport) {
            if (transport.request.success()) {
                $(createElement).select('input').each(function(elem) {
                    if (elem.type == 'text') {
                        elem.observe('keypress', noenter);
                    }
                });
            }
        }
    });
}
function _wfisavenew(formelem) {
    var params = Form.serialize(formelem);
    new Ajax.Updater(newitemli,
        ctlinks.workflowSave, {
        parameters: params,
        evalScripts: true,
        onComplete: function(transport) {
            if (transport.request.success() && !newitemli.down('div.wfitemEditForm')) {
                $(newitemli).highlight();
                $('wfnewbutton').show();
                _showWFItemControls();
                $('workflowDropfinal').setAttribute('wfitemNum', parseInt(newitemli.getAttribute('wfitemNum')) + 1);
                newitemli = null;
            }
        }
    });
}
function _wficancelnew() {
    var olist = $('workflowContent').down('ol');
    $(olist).removeChild(newitemli);
    newitemli = null;
    $('wfnewbutton').show();
    _showWFItemControls();
}
function _hideWFItemControls() {
    $$('#workflowContent span.wfitemcontrols').each(Element.hide);
    $('wfundoredo').hide();
    $('wfnewbutton').hide();
}
function _updateEmptyMessage() {
    var x = $('workflowContent').down('ol li');
    if (x) {
        $('wfempty').hide();
    } else {
        $('wfempty').show();
    }
}
function _showWFItemControls() {
    $$('#workflowContent span.wfitemcontrols').each(Element.show);
    $('wfundoredo').show();
    $('wfnewbutton').show();
    _updateWFUndoRedo();
    _enableDragdrop();
    _updateEmptyMessage();
}

function _doMoveItem(from, to) {
    var params = {fromnum:from,tonum:to,edit:true};
    if (curSEID) {
        params['scheduledExecutionId'] = curSEID;
    }

    new Ajax.Updater($('workflowContent').down('ol'),
        ctlinks.workflowReorder, {
        parameters: params,
        evalScripts:true,
        onComplete: function(transport) {
            if (transport.request.success()) {
                newitemli = null;
                $('wfnewbutton').show();
                _showWFItemControls();
            }
        }
    });
}
function _doRemoveItem(num) {
    var params = {delnum:num,edit:true};
    if (curSEID) {
        params['scheduledExecutionId'] = curSEID;
    }
    Effect.Fade($('wfivis_' + num), {duration:0.2,afterFinish:
        function(f) {
            new Ajax.Updater($('workflowContent').down('ol'),
                ctlinks.workflowRemove, {
                parameters: params,
                evalScripts:true,
                onComplete: function(transport) {
                    if (transport.request.success()) {
                        newitemli = null;
                        $('wfnewbutton').show();
                        _showWFItemControls();
                    }
                }
            });
        }
    });
}
function _doUndoWFAction() {
    var params = {edit:true};
    if (curSEID) {
        params['scheduledExecutionId'] = curSEID;
    }

    new Ajax.Updater($('workflowContent').down('ol'),
        ctlinks.workflowUndo, {
        parameters: params,
        evalScripts:true,
        onComplete: function(transport) {
            if (transport.request.success()) {
                newitemli = null;
                $('wfnewbutton').show();
                _showWFItemControls();
            }
        }
    });
}
function _doRedoWFAction() {
    var params = {edit:true};
    if (curSEID) {
        params['scheduledExecutionId'] = curSEID;
    }

    new Ajax.Updater($('workflowContent').down('ol'),
        ctlinks.workflowRedo, {
        parameters: params,
        evalScripts:true,
        onComplete: function(transport) {
            if (transport.request.success()) {
                newitemli = null;
                $('wfnewbutton').show();
                _showWFItemControls();
            }
        }
    });
}
function _doResetWFAction() {
    var params = {edit:true};
    if (curSEID) {
        params['scheduledExecutionId'] = curSEID;
    }

    new Ajax.Updater($('workflowContent').down('ol'),
        ctlinks.workflowRevert, {
        parameters: params,
        evalScripts:true,
        onComplete: function(transport) {
            if (transport.request.success()) {
                newitemli = null;
                $('wfnewbutton').show();
                _showWFItemControls();
            }
        }
    });
}
function _updateWFUndoRedo() {
    var params = {};
    if (curSEID) {
        params['scheduledExecutionId'] = curSEID;
    }
    new Ajax.Updater($('wfundoredo'), ctlinks.workflowRenderUndo, {parameters:params});
}


///XXX Drag drop
function moveDragItem(dragged, droparea) {
    var num = $(dragged).getAttribute('wfitemNum');
    var to = $(droparea).getAttribute('wfitemNum');

    if (to > num) {
        to = to - 1;
    }

    _doMoveItem(num, to);
}
function _enableDragdrop() {
    $$('#workflowContent ol li').each(function(item) {
        new Draggable(
            item,
        {
            revert: 'failure',
            ghosting: false,
            constraint:'vertical',
            handle:'dragHandle',
            scroll: window,
            onStart:function(d) {
                $('workflowDropfinal').show();
            },
            onEnd:function(d) {
                $('workflowDropfinal').hide();
            }
        }
            );
    });

    $$('#workflowContent ol li').each(function(item) {
        Droppables.add(item, {
            hoverclass: 'hoverActive',
            onDrop: moveDragItem
        }
            );
        $(item).addClassName("ready");
    });
    $$('#workflowDropfinal').each(function(item) {
        Droppables.add(item, {
            hoverclass: 'hoverActive',
            onDrop: moveDragItem
        }
            );
        $(item).addClassName("ready");
    });
}
/** end wf edit code */

/** common Undo/Redo code */
function _doRevertAction(key) {
    if ('workflow' == key) {
        return _doResetWFAction();
    } else if ('opts' == key) {
        return _doRevertOptsAction();
    }
    return null;
}
function _doRedoAction(key) {
    if ('workflow' == key) {
        return _doRedoWFAction();
    } else if ('opts' == key) {
        return _doRedoOptsAction();
    }
    return null;
}
function _doUndoAction(key) {
    if ('workflow' == key) {
        return _doUndoWFAction();
    } else if ('opts' == key) {
        return _doUndoOptsAction();
    }
    return null;
}

/** end Common Undo/Redo code*/


/** begin Option edit code */


var newoptli;
function _showOptControls() {
    $$('#optionsContent .opteditcontrols').each(Element.show);
    $('optnewbutton').show();
    _updateOptsUndoRedo();
    _showOptEmptyMessage();
    $('optsload').innerHTML = '';
}
function _showOptEmptyMessage() {
    var x = $('optionsContent').down('ul li');
    if (x) {
        $('optempty').hide();
        $('optheader').show();
    } else {
        $('optempty').show();
        $('optheader').hide();
    }
}
function _hideOptControls() {
    $$('#optionsContent .opteditcontrols').each(Element.hide);
    $('optnewbutton').hide();
    $('optsload').innerHTML = '';
}
function _updateOptsUndoRedo() {
    var params = {};
    if (curSEID) {
        params['scheduledExecutionId'] = curSEID;
    }
    new Ajax.Updater($('optundoredo'), ctlinks.editOptsRenderUndo, {parameters:params});
}

function _configureInputRestrictions(target) {
    $(target).select('input').each(function(elem) {
        if (elem.type == 'text') {
            elem.observe('keypress', noenter);
        }
    });
    $(target).select('input.restrictOptName').each(function(elem) {
        if (elem.type == 'text') {
            elem.observe('keypress', onlychars.curry('[a-zA-Z_0-9.\\t]'));
        }
    });
}

function _optedit(name, elem) {
    var params = {name:name};
    if (curSEID) {
        params['scheduledExecutionId'] = curSEID;
    }
    $('optsload').loading();
    new Ajax.Updater(elem,
        ctlinks.editOptsEdit, {
        parameters: params,
        evalScripts:true,
        onSuccess: function(transport) {
            _hideOptControls();
        },
        onComplete: function(transport) {
            if (transport && transport.request.success()) {
                _configureInputRestrictions(elem);
            }
        },
        onFailure: function(transport) {
            alert("error: " + transport);
        }
    });
}

function _optview(name, target) {
    var params = {name:name,edit:true};
    if (curSEID) {
        params['scheduledExecutionId'] = curSEID;
    }
    new Ajax.Updater(target,
        ctlinks.editOptsRender, {
        parameters: params,
        evalScripts:true,
        onComplete: function(transport) {
            if (transport.request.success()) {
                _showOptControls();
            }
        }
    });
}
function _optsave(formelem, target) {
    $('optsload').loading();
    new Ajax.Updater(target,
        ctlinks.editOptsSave, {
        parameters: Form.serialize(formelem),
        evalScripts: true,
        onComplete: function(transport) {
            if (transport.request.success()) {
                if (!$(target).down('div.optEditForm')) {
                    _showOptControls();
                    $(target).highlight();
                } else {
                    _configureInputRestrictions(target);
                    _hideOptControls();
                }
            }
        }
    });
}
function _optaddnewIfNone() {
    //if no options in the list, load new edit form:
    var litems = $$('#optionsContent ul li');
    if (!litems || 0 == litems.length) {
        _optaddnew();
    }
}
function _optaddnew() {
    var params = {newoption:true};
    if (curSEID) {
        params['scheduledExecutionId'] = curSEID;
    }
    _hideOptControls();
    var olist = $('optionsContent').down('ul');
    var litems = $$('#optionsContent ul li');
    var num = litems.length;
    newoptli = document.createElement('li');
    if (num % 2 == 1) {
        newoptli.addClassName('alternate');
    }
    newoptli.addClassName('optEntry');
    var createElement = document.createElement('div');
    createElement.setAttribute('id','optvis_' + num);
    newoptli.appendChild(createElement);
    olist.appendChild(newoptli);
    $('optsload').loading();
    new Ajax.Updater(createElement,
        ctlinks.editOptsEdit, {
        parameters: params,
        evalScripts:true,
        onComplete: function(transport) {
            if (transport && transport.request.success()) {
                _configureInputRestrictions(createElement);
                _hideOptControls();
            }
            $('optsload').innerHTML = '';
        }
    });
}

function _optcancelnew() {
    var olist = $('optionsContent').down('ul');
    $(olist).removeChild(newoptli);
    newoptli = null;
    _showOptControls();
}

function _reloadOpts() {
    var params = {newoption:true,edit:true};
    if (curSEID) {
        params['scheduledExecutionId'] = curSEID;
    }
    var optslist = $('optionsContent').down('ul.options');
    $('optsload').loading();
    new Ajax.Updater(optslist,
        ctlinks.editOptsRenderAll, {
        parameters: params,
        evalScripts: true,
        onComplete: function(transport) {
            if (transport.request.success()) {
                _showOptControls();
            }
        }
    });
}


function _summarizeOpts() {
    var params = {newoption:true,edit:true};
    if (curSEID) {
        params['scheduledExecutionId'] = curSEID;
    }
    var optssummary = $('optssummary');
    $('optsload').loading();
    new Ajax.Updater(optssummary,
        ctlinks.editOptsRenderSummary, {
        parameters: params,
        evalScripts: true,
        onComplete: function(transport) {
            if (transport.request.success()) {
                _showOptControls();
            }
        }
    });
}

function _optsavenew(formelem) {
    var params = Form.serialize(formelem);
    $('optsload').loading();
    new Ajax.Updater(newoptli,
        ctlinks.editOptsSave, {
        parameters: params,
        evalScripts: true,
        onComplete: function(transport) {
            if (transport.request.success() && !newoptli.down('div.optEditForm')) {
                $(newoptli).highlight();
                newoptli = null;
                _showOptControls();
                _reloadOpts();
            } else if (transport.request.success() && newoptli.down('div.optEditForm')) {
                _configureInputRestrictions(newoptli);
                _hideOptControls();
            }
        }
    });
}

function _doRemoveOption(name, elem) {
    var params = {name:name,edit:true};
    if (curSEID) {
        params['scheduledExecutionId'] = curSEID;
    }
    $('optsload').loading();
    Effect.Fade($(elem), {duration:0.2,afterFinish:
        function(f) {
            new Ajax.Updater($('optionsContent').down('ul'),
                ctlinks.editOptsRemove, {
                parameters: params,
                evalScripts:true,
                onComplete: function(transport) {
                    if (transport.request.success()) {
                        _showOptControls();
                    }
                }
            });
        }
    });
}

function _doUndoOptsAction() {
    var params = {edit:true};
    if (curSEID) {
        params['scheduledExecutionId'] = curSEID;
    }

    new Ajax.Updater($('optionsContent').down('ul'),
        ctlinks.editOptsUndo, {
        parameters: params,
        evalScripts:true,
        onComplete: function(transport) {
            if (transport.request.success()) {
                _showOptControls();
            }
        }
    });
}
function _doRedoOptsAction() {
    var params = {edit:true};
    if (curSEID) {
        params['scheduledExecutionId'] = curSEID;
    }

    new Ajax.Updater($('optionsContent').down('ul'),
        ctlinks.editOptsRedo, {
        parameters: params,
        evalScripts:true,
        onComplete: function(transport) {
            if (transport.request.success()) {
                _showOptControls();
            }
        }
    });
}
function _doRevertOptsAction() {
    var params = {edit:true};
    if (curSEID) {
        params['scheduledExecutionId'] = curSEID;
    }

    new Ajax.Updater($('optionsContent').down('ul'),
        ctlinks.editOptsRevert, {
        parameters: params,
        evalScripts:true,
        onComplete: function(transport) {
            if (transport.request.success()) {
                _showOptControls();
            }
        }
    });
}

