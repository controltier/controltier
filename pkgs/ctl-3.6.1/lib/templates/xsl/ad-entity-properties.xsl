<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
<xsl:output method="text"/>

<xsl:variable name="entityName" select="/viewdoc/view/entities/entity/@name"/>
<xsl:variable name="entityType" select="/viewdoc/view/entities/entity/@class"/>
<xsl:variable name="resPrefix" select="concat($entityType, '.', $entityName, '.')"/>

<!--**************************************************************************
    ** "/" template
    ***********************************************************************-->

<xsl:template match="/">
<xsl:apply-templates select="viewdoc"/>
</xsl:template>

<!--**************************************************************************
    ** "viewdoc" template
    ***********************************************************************-->

<xsl:template match="viewdoc">viewdoc.author=<xsl:value-of select="@author"/>
viewdoc.create-date=<xsl:value-of select="@create-date"/>
viewdoc.name=<xsl:value-of select="@name"/>
viewdoc.server=<xsl:value-of select="@server" />
viewdoc.template=<xsl:value-of select="page-template/StoredResource/collection"/>/<xsl:value-of select="page-template/StoredResource/key-name"/>
viewdoc.framework.antdepo.version=1.0
viewdoc.proximity-constraint=<xsl:value-of select="view/constraints/proximity-constraint"/>
viewdoc.direction-constraint=<xsl:value-of select="view/constraints/direction-constraint"/>
entity.depot=<xsl:value-of select="@project"/>
entity.name=<xsl:value-of select="/viewdoc/entities/entity[@role='target']/@name"/>
entity.classname=<xsl:value-of select="substring-after(/viewdoc/entities/entity[@role='target']/@class,'#')"/>
entity.mapref-uri=<xsl:value-of select="/viewdoc/entities/entity[@role='target']/@mapref-uri"/>
entity.description=<xsl:value-of select="/viewdoc/entities/entity[@role='target']/doc"/>
<xsl:apply-templates select="entities"/>
</xsl:template>

<!--**************************************************************************
    ** "entities" template
    ***********************************************************************-->
<xsl:template match="entities">
<xsl:apply-templates select="entity"/>
</xsl:template>

<!--**************************************************************************
    ** "entity" template
    ***********************************************************************-->
<xsl:template match="entity">
<xsl:apply-templates select="referer"/>
<xsl:apply-templates select="resources"/>
<xsl:apply-templates select="setting"/>
<xsl:apply-templates select="command"/>
<xsl:apply-templates select="statistic"/>
<xsl:apply-templates select="documents"/>
</xsl:template> 


<!--**************************************************************************
    ** "referer" template
    ***********************************************************************-->
<xsl:template match="referer">
referer.name=<xsl:value-of select="$entityName"/>
referer.type=<xsl:value-of select="$entityType"/>
referer.mapref-uri=<xsl:value-of select="@mapref-uri"/>
</xsl:template>

<!--**************************************************************************
    ** "resources" template
    ***********************************************************************-->
<xsl:template match="resources">


  <xsl:for-each
    select="assembly[not(@type=preceding-sibling::assembly/@type) and not(@order='Deployment')]">
    <xsl:variable name="type">
      <xsl:value-of select="./@type"/>
    </xsl:variable>
    <xsl:variable name="nameList">
      <xsl:for-each select="../assembly[@type=$type]">
	<xsl:value-of select="name"/>
	<xsl:if test="position() != last()">
          <xsl:text>,</xsl:text>
        </xsl:if>
      </xsl:for-each>
    </xsl:variable>
assemblies.<xsl:value-of select="substring-after($type,'#')"/>.names=<xsl:value-of select="$nameList"/>
  </xsl:for-each>

<xsl:apply-templates select="assembly"/>

  <xsl:for-each
     select="assembly[not(@type=preceding-sibling::assembly/@type) and @order='Deployment']">
    <xsl:variable name="type">
      <xsl:value-of select="./@type"/>
    </xsl:variable>
    <xsl:variable name="nameList">
      <xsl:for-each select="../assembly[@type=$type]">
	<xsl:value-of select="name"/>
	<xsl:if test="position() != last()">
          <xsl:text>,</xsl:text>
        </xsl:if>
      </xsl:for-each>
    </xsl:variable>
deployments.<xsl:value-of select="substring-after($type,'#')"/>.names=<xsl:value-of select="$nameList"/>
  </xsl:for-each>


  <xsl:for-each select="command[not(@type=preceding-sibling::command/@type)]">
    <xsl:variable name="type">
      <xsl:value-of select="./@type"/>
    </xsl:variable>
    <xsl:variable name="nameList">
      <xsl:for-each select="../command[@type=$type]">
	<xsl:value-of select="name"/>
	<xsl:if test="position() != last()">
          <xsl:text>,</xsl:text>
        </xsl:if>
      </xsl:for-each>
    </xsl:variable>
commands.<xsl:value-of select="substring-after($type,'#')"/>.names=<xsl:value-of select="$nameList"/>
  </xsl:for-each>

<xsl:apply-templates select="command"/>

<xsl:for-each select="setting[not(@type=preceding-sibling::setting/@type)]">
    <xsl:variable name="type">
      <xsl:value-of select="./@type"/>
    </xsl:variable>
    <xsl:variable name="nameList">
      <xsl:for-each select="../setting[@type=$type]">
	<xsl:value-of select="name"/>
	<xsl:if test="position() != last()">
          <xsl:text>,</xsl:text>
        </xsl:if>
      </xsl:for-each>
    </xsl:variable>
settings.<xsl:value-of select="substring-after($type,'#')"/>.names=<xsl:value-of select="$nameList"/>
</xsl:for-each>
<xsl:apply-templates select="setting"/>


  <xsl:for-each select="statistic[not(@type=preceding-sibling::statistic/@type)]">
    <xsl:variable name="type">
      <xsl:value-of select="./@type"/>
    </xsl:variable>
    <xsl:variable name="nameList">
      <xsl:for-each select="../statistic[@type=$type]">
	<xsl:value-of select="name"/>
	<xsl:if test="position() != last()">
          <xsl:text>,</xsl:text>
        </xsl:if>
      </xsl:for-each>
    </xsl:variable>
statistics.<xsl:value-of select="substring-after($type,'#')"/>.names=<xsl:value-of select="$nameList"/>
  </xsl:for-each>
<xsl:apply-templates select="statistic"/>

  <xsl:for-each select="node[not(@type=preceding-sibling::node/@type)]">
    <xsl:variable name="type">
      <xsl:value-of select="./@type"/>
    </xsl:variable>
    <xsl:variable name="nameList">
      <xsl:for-each select="../node[@type=$type]">
	<xsl:value-of select="name"/>
	<xsl:if test="position() != last()">
          <xsl:text>,</xsl:text>
        </xsl:if>
      </xsl:for-each>
    </xsl:variable>
nodes.<xsl:value-of select="substring-after($type,'#')"/>.names=<xsl:value-of select="$nameList"/>
  </xsl:for-each>
<xsl:apply-templates select="node"/>


  <xsl:for-each select="package[not(@type=preceding-sibling::package/@type)]">
    <xsl:variable name="type">
      <xsl:value-of select="./@type"/>
    </xsl:variable>
    <xsl:variable name="nameList">
      <xsl:for-each select="../package[@type=$type]">
        <xsl:value-of select="name"/>
        <xsl:if test="position() != last()">
          <xsl:text>,</xsl:text>
        </xsl:if>
      </xsl:for-each>
    </xsl:variable>
packages.<xsl:value-of select="substring-after($type,'#')"/>.names=<xsl:value-of select="$nameList"/>
  </xsl:for-each>
<xsl:apply-templates select="package"/>




</xsl:template>

<!--**************************************************************************
    ** "documents" template
    ***********************************************************************-->
<xsl:template match="documents">

  <xsl:variable name="docList">
    <xsl:for-each select="document">
      <xsl:value-of select="@name"/>
      <xsl:if test="position() != last()">
	<xsl:text>,</xsl:text>
      </xsl:if>
    </xsl:for-each>
  </xsl:variable>
documents.<xsl:value-of select="../@name"/>.names=<xsl:value-of select="$docList"/>
  <xsl:apply-templates select="document"/>
</xsl:template>

<!--**************************************************************************
    ** "document" template
    ***********************************************************************-->
<xsl:template match="document">
document.<xsl:value-of select="@name"/>.outputdir=<xsl:value-of
						     select="@path"/>
document.<xsl:value-of select="@name"/>.filetype=<xsl:value-of
						     select="@type"/>
document.<xsl:value-of select="@name"/>.modify-date=<xsl:value-of select="@modify-date"/>
document.<xsl:value-of select="@name"/>.exists=<xsl:value-of select="@exists"/>
document.<xsl:value-of select="@name"/>.template=<xsl:value-of select="template/@name"/>
document.<xsl:value-of select="@name"/>.templatedir=<xsl:value-of select="template/@path"/>
document.<xsl:value-of select="@name"/>.templatetype=<xsl:value-of select="template/@type"/>
document.<xsl:value-of select="@name"/>.proximity-constraint=<xsl:value-of select="constraints/proximity-constraint"/>
document.<xsl:value-of select="@name"/>.direction-constraint=<xsl:value-of select="constraints/direction-constraint"/>

</xsl:template>


<!--**************************************************************************
    ** "assembly" template
    ***********************************************************************-->
<xsl:template match="assembly">
  <xsl:variable name="obj">
    <xsl:value-of select="substring-after(@type,'#')"/>.<xsl:value-of select="name"/>
  </xsl:variable>
assembly.<xsl:value-of select="$obj"/>.revision=<xsl:value-of
						   select="@revision"/>
assembly.<xsl:value-of select="$obj"/>.doc=<xsl:value-of
					      select="doc"/>
assembly.<xsl:value-of select="$obj"/>.mapref-uri=<xsl:value-of
						     select="@mapref-uri"/>
</xsl:template>

<!--**************************************************************************
    ** "setting" template
    ***********************************************************************-->
<xsl:template match="setting">
  <xsl:variable name="obj">
    <xsl:value-of select="substring-after(@type,'#')"/>.<xsl:value-of select="name"/>
  </xsl:variable>
setting.<xsl:value-of select="$obj"/>.value=<xsl:value-of
					       select="value"/>
setting.<xsl:value-of select="$obj"/>.settingType=<xsl:value-of
						     select="type"/>
setting.<xsl:value-of select="$obj"/>.doc=<xsl:value-of
					     select="doc"/>
setting.<xsl:value-of select="$obj"/>.mapref-uri=<xsl:value-of
						    select="@mapref-uri"/>

</xsl:template>

<!--**************************************************************************
    ** "command" template
    ***********************************************************************-->
<xsl:template match="command">
  <xsl:variable name="obj">
    <xsl:value-of select="substring-after(@type,'#')"/>.<xsl:value-of select="name"/>
  </xsl:variable>
command.<xsl:value-of select="$obj"/>.execution-string=<xsl:value-of
							  select="execution-string"/>
command.<xsl:value-of select="$obj"/>.argument-string=<xsl:value-of
							  select="argument-string"/>
command.<xsl:value-of select="$obj"/>.controller=<xsl:value-of
						    select="controller"/>
command.<xsl:value-of select="$obj"/>.doc=<xsl:value-of
					     select="doc"/>
command.<xsl:value-of select="$obj"/>.mapref-uri=<xsl:value-of
						    select="@mapref-uri"/>
</xsl:template>

<!--**************************************************************************
    ** "statistic" template
    ***********************************************************************-->
<xsl:template match="statistic">
  <xsl:variable name="obj">
    <xsl:value-of select="substring-after(@type,'#')"/>.<xsl:value-of select="name"/>
  </xsl:variable>
statistic.<xsl:value-of select="$obj"/>.metricType=<xsl:value-of
						      select="type"/>
statistic.<xsl:value-of select="$obj"/>.doc=<xsl:value-of
					       select="doc"/>
statistic.<xsl:value-of select="$obj"/>.mapref-uri=<xsl:value-of
						      select="@mapref-uri"/>
</xsl:template>


<!--**************************************************************************
    ** "node" template
    ***********************************************************************-->
<xsl:template match="node">
  <xsl:variable name="obj">
    <xsl:value-of select="substring-after(@type,'#')"/>.<xsl:value-of select="name"/>
  </xsl:variable>
node.<xsl:value-of select="$obj"/>.os-family=<xsl:value-of
							  select="os-family"/>
node.<xsl:value-of select="$obj"/>.os-name=<xsl:value-of
						    select="os-name"/>
node.<xsl:value-of select="$obj"/>.os-arch=<xsl:value-of
						    select="os-arch"/>
node.<xsl:value-of select="$obj"/>.os-version=<xsl:value-of
						    select="os-version"/>
node.<xsl:value-of select="$obj"/>.hostname=<xsl:value-of
						    select="hostname"/>
node.<xsl:value-of select="$obj"/>.doc=<xsl:value-of
					     select="doc"/>
node.<xsl:value-of select="$obj"/>.mapref-uri=<xsl:value-of
						    select="@mapref-uri"/>
</xsl:template>

<!--**************************************************************************
    ** "package" template
    ***********************************************************************-->
<xsl:template match="package">
  <xsl:variable name="obj">
    <xsl:value-of select="substring-after(@type,'#')"/>.<xsl:value-of select="name"/>
  </xsl:variable>
package.<xsl:value-of select="$obj"/>.package-arch=<xsl:value-of
                                                          select="package-arch"/>
package.<xsl:value-of select="$obj"/>.package-buildtime=<xsl:value-of
                                                    select="package-buildtime"/>
package.<xsl:value-of select="$obj"/>.package-vendor=<xsl:value-of
                                                    select="package-vendor"/>
package.<xsl:value-of select="$obj"/>.package-base=<xsl:value-of
                                                    select="package-base"/>
package.<xsl:value-of select="$obj"/>.package-filename=<xsl:value-of
                                                    select="package-filename"/>
package.<xsl:value-of select="$obj"/>.package-release=<xsl:value-of
                                                    select="package-release"/>
package.<xsl:value-of select="$obj"/>.package-version=<xsl:value-of
                                                    select="package-version"/>
package.<xsl:value-of select="$obj"/>.doc=<xsl:value-of
                                             select="doc"/>
package.<xsl:value-of select="$obj"/>.mapref-uri=<xsl:value-of
                                                    select="@mapref-uri"/>
</xsl:template>


<!--**************************************************************************
    ** "deployment" template
    ***********************************************************************-->
<xsl:template match="assembly[@order='Deployment']">
  <xsl:variable name="obj">
    <xsl:value-of select="substring-after(@type,'#')"/>.<xsl:value-of select="name"/>
  </xsl:variable>
deployment.<xsl:value-of select="$obj"/>.basedir=<xsl:value-of
                                                          select="basedir"/>
deployment.<xsl:value-of select="$obj"/>.doc=<xsl:value-of
                                             select="doc"/>
deployment.<xsl:value-of select="$obj"/>.mapref-uri=<xsl:value-of
                                                    select="@mapref-uri"/>
</xsl:template>



</xsl:stylesheet>
