<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0"
		xmlns:xsl="http://www.w3.org/1999/XSL/Transform">

<xsl:output method="text"/>

<xsl:variable name="depotName" select="/viewdoc/@project"/>
<xsl:variable name="server" select="/viewdoc/@server"/>
<xsl:variable name="targetName"
	      select="/viewdoc/entities/entity[@role='target']/@name"/>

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
viewdoc.proximity-constraint=<xsl:value-of select="view/constraints/proximity-constraint"/>
viewdoc.direction-constraint=<xsl:value-of select="view/constraints/direction-constraint"/>
entity.depot=<xsl:value-of select="$depotName"/>
entity.name=<xsl:value-of select="$targetName"/>
entity.classname=<xsl:value-of select="substring-after(entities/entity[@role='target']/@class,'#')"/>
entity.mapref-uri=<xsl:value-of select="entities/entity[@role='target']/@mapref-uri"/>
entity.description=<xsl:value-of
		      select="entities/entity[@role='target']/doc"/>
  
  <xsl:variable name="nodeList">

<!-- ****
     ** nodes.list: node1,node2,...,nodeN
     ** This loop depends on selecting down to the specific type
     ** in order for the comma formatting to work using position()
     ** and last() functions. If other class names should be included
     ** the XPath expr will need to be adjusted to OR in the string
     **** -->
    <xsl:for-each select="entities/entity[@role='target']/resources/assembly[@type='http://www.opendepo.org/DepOnt#Node']">
	<xsl:value-of select="name"/>
	<xsl:if test="position() != last()">
          <xsl:text>,</xsl:text>
        </xsl:if>

    </xsl:for-each>
  </xsl:variable>
nodes.list=<xsl:value-of select="$nodeList"/>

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
  <!-- if class name contains string 'Deployment' then look 
       at its resources -->
  <xsl:if test="contains(@class, 'Deployment')">
    <xsl:for-each select="./referers/referer/@class">
      <xsl:if test="contains(., 'Node')">
	<xsl:variable name="host" select="../@name"/>

	<xsl:variable name="depkeyPrefix">
	  <xsl:call-template name="deployment">
	    <xsl:with-param name="depot" select="$depotName"/>
	    <xsl:with-param name="entityType"
			    select="substring-after(../../../@class,'#')"/>
	    <xsl:with-param name="entityName" select="../../../@name"/>
	    <xsl:with-param name="host" select="$host"/>
	    <xsl:with-param name="module"
			    select="../../../resources/command/controller"/>
	  </xsl:call-template>
	</xsl:variable>
	<xsl:value-of select="$depkeyPrefix"/>.server=<xsl:value-of
							 select="$server"/>
	<xsl:value-of select="$depkeyPrefix"/>.depotMgr=<xsl:value-of
							   select="$targetName"/>

	<xsl:variable name="hostRefererClass"
		      select="/viewdoc/entities/entity[@name=$host]/referers/referer/@class"
		      />
	<xsl:variable name="hostRefererName"
		      select="/viewdoc/entities/entity[@name=$host]/referers/referer/@name"
		      />
	<xsl:if test="contains($hostRefererClass, 'Nodegroup')">
	  <xsl:value-of select="$depkeyPrefix"/>.nodegroup=<xsl:value-of
							      select="$hostRefererName"/>
	</xsl:if>
      </xsl:if>
    </xsl:for-each>
  </xsl:if>

</xsl:template> 


<!--**************************************************************************
    ** "resources" template
    ***********************************************************************-->
<xsl:template match="resources">

<xsl:apply-templates select="assembly"/>
</xsl:template>

<!--**************************************************************************
    ** "deployment" record prefix template
    ***********************************************************************-->
<xsl:template name="deployment">
  <xsl:param name="depot"/>
  <xsl:param name="entityType"/>
  <xsl:param name="entityName"/>
  <xsl:param name="host"/>
  <xsl:param name="module"/>
deployment.<xsl:value-of select="$depot"/>.<xsl:value-of
  select="$entityType"/>.<xsl:value-of
  select="$entityName"/>.<xsl:value-of select="$host"/>.<xsl:value-of
  select="$module"/>
</xsl:template>






</xsl:stylesheet>
