<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0" xmlns:fo="http://www.w3.org/1999/XSL/Format" xmlns:fox="http://xml.apache.org/fop/extensions" xmlns:xi="http://www.w3.org/2001/Xinclude" xmlns:foa="http://fabio">

    <xsl:param name="absURLBase">http://localhost:8080</xsl:param>
    <xsl:param name="BGCOLOR_ODD">#EEEEEE</xsl:param>
    <xsl:param name="BGCOLOR_EVEN">#FFFFFF</xsl:param>

    <xsl:attribute-set name="normal" foa:class="block">
    </xsl:attribute-set>
    <xsl:attribute-set name="header1" foa:class="block">
        <xsl:attribute name="font-weight">bold</xsl:attribute>
        <xsl:attribute name="font-size">large</xsl:attribute>
    </xsl:attribute-set>
    <xsl:attribute-set name="presentation" foa:class="block">
<!--        <xsl:attribute name="margin-left">0.5in</xsl:attribute>-->
    </xsl:attribute-set>
    <xsl:attribute-set name="plainCell" foa:class="table-cell">
        <xsl:attribute name="line-height">12pt</xsl:attribute>
        <xsl:attribute name="font-size">10pt</xsl:attribute>
        <xsl:attribute name="space-before.optimum">1.5pt</xsl:attribute>
        <xsl:attribute name="space-after.optimum">1.5pt</xsl:attribute>
        <xsl:attribute name="keep-together">always</xsl:attribute>
        <xsl:attribute name="padding">2pt</xsl:attribute>
    </xsl:attribute-set>
    <xsl:attribute-set name="titleCell" foa:class="table-cell">
        <xsl:attribute name="line-height">12pt</xsl:attribute>
        <xsl:attribute name="font-size">12pt</xsl:attribute>
        <xsl:attribute name="space-before.optimum">1.5pt</xsl:attribute>
        <xsl:attribute name="space-after.optimum">1.5pt</xsl:attribute>
        <xsl:attribute name="keep-together">always</xsl:attribute>
        <xsl:attribute name="padding">2pt</xsl:attribute>
        <xsl:attribute name="font-weight">bold</xsl:attribute>
        <xsl:attribute name="border-top-style">solid</xsl:attribute>
        <xsl:attribute name="border-top-color">#DDDDDD</xsl:attribute>
        <xsl:attribute name="border-top-width">1pt</xsl:attribute>
    </xsl:attribute-set>
    <xsl:attribute-set name="smallCell" foa:class="table-cell">
        <xsl:attribute name="line-height">11pt</xsl:attribute>
        <xsl:attribute name="font-size">8pt</xsl:attribute>
        <xsl:attribute name="space-before.optimum">1.5pt</xsl:attribute>
        <xsl:attribute name="space-after.optimum">1.5pt</xsl:attribute>
        <xsl:attribute name="keep-together">always</xsl:attribute>
        <xsl:attribute name="padding">1pt</xsl:attribute>
    </xsl:attribute-set>
    <xsl:attribute-set name="plain" foa:class="table-row">
    </xsl:attribute-set>
    <xsl:attribute-set name="plainInline" foa:class="inline">
        <xsl:attribute name="line-height">12pt</xsl:attribute>
        <xsl:attribute name="font-size">10pt</xsl:attribute>
        <xsl:attribute name="space-before.optimum">1.5pt</xsl:attribute>
        <xsl:attribute name="space-after.optimum">1.5pt</xsl:attribute>
        <xsl:attribute name="keep-together">always</xsl:attribute>
    </xsl:attribute-set>
    <xsl:attribute-set name="boldTitle" foa:class="inline">
        <xsl:attribute name="font-weight">bold</xsl:attribute>
        <xsl:attribute name="font-size">large</xsl:attribute>
    </xsl:attribute-set>
    <xsl:attribute-set name="plainTable" foa:class="table">
    </xsl:attribute-set>
    <xsl:attribute-set name="plain2" foa:class="table">
    </xsl:attribute-set>
    <xsl:attribute-set name="tableHeaderBorder" foa:class="table-cell">
        <xsl:attribute name="border-bottom-style">solid</xsl:attribute>
        <xsl:attribute name="border-bottom-color">#AAAAAA</xsl:attribute>
        <xsl:attribute name="border-bottom-width">1pt</xsl:attribute>
    </xsl:attribute-set>
    <xsl:attribute-set name="tableCellBorder" foa:class="table-cell">
        <xsl:attribute name="border-style">solid</xsl:attribute>
        <xsl:attribute name="border-color">#DDDDDD</xsl:attribute>
        <xsl:attribute name="border-width">1pt</xsl:attribute>
    </xsl:attribute-set>
    <xsl:attribute-set name="pageRowOdd" foa:class="table-row">
        <xsl:attribute name="background-color">#DDDDDD</xsl:attribute>
    </xsl:attribute-set>
    <xsl:attribute-set name="pageRowEven" foa:class="table-row">
        <xsl:attribute name="background-color">#FFFFFF</xsl:attribute>
    </xsl:attribute-set>


  <xsl:output method="xml" encoding="UTF-8" indent="yes"></xsl:output>
  <xsl:template match="/">
    <fo:root xmlns:fo="http://www.w3.org/1999/XSL/Format">
      <fo:layout-master-set>
        <fo:simple-page-master page-width="8.5in" master-name="default" page-height="11in" margin-bottom="0.5in" margin-top="0.5in" margin-left="0.5in" margin-right="0.5in">
            <fo:region-before extent="2em"/>
            <fo:region-body margin-bottom="2em" margin-top="2em"/>
            <fo:region-after extent="2em"/>
        </fo:simple-page-master>
        <fo:page-sequence-master master-name="defaultSeq">
          <fo:repeatable-page-master-reference master-reference="default"/>
        </fo:page-sequence-master>
      </fo:layout-master-set>
      <fo:page-sequence  master-reference="defaultSeq">
        <fo:static-content flow-name="xsl-region-before">
            <xsl:apply-templates select="/report/title"/>
        </fo:static-content>

          <fo:static-content flow-name="xsl-region-after">
              <fo:block  text-align-last="end" xsl:use-attribute-sets="plainInline">
                <!-- (c) ControlTier-->
                 <fo:page-number/>
              </fo:block>
          </fo:static-content>
        <fo:flow  flow-name="xsl-region-body">



            <xsl:apply-templates select="/report"/>


        </fo:flow >
      </fo:page-sequence >
    </fo:root>
  </xsl:template>
  <xsl:template match="report/title" foa:name="title" foa:group="emphasis" foa:class="inline" >
      <fo:block xsl:use-attribute-sets="plainInline boldTitle">
      <xsl:apply-templates/>
      </fo:block>
  </xsl:template>
    <xsl:template match="report">

        <fo:block space-before.optimum="1.5pt" space-after.optimum="1.5pt" keep-together="always" font-weight="bold" line-height="32pt" font-size="16pt">
            <xsl:value-of select="/report/title"/>
        </fo:block>

        <fo:table text-align="left" table-layout="fixed">
            <fo:table-column column-width="2.0in"/>
            <fo:table-column column-width="3.0in"/>
            <fo:table-body>
                <fo:table-row>
                    <fo:table-cell>
                        <fo:block line-height="12pt" space-before.optimum="1.5pt" space-after.optimum="1.5pt" keep-together="always">
                        <fo:table text-align="left" table-layout="fixed">
                            <fo:table-column column-width="1in"/>
                            <fo:table-column column-width="1in"/>
                            <fo:table-body>
                                <fo:table-row>
                                    <fo:table-cell>
                                        <fo:block text-align-last="end"  line-height="12pt" space-before.optimum="1.5pt" space-after.optimum="1.5pt" keep-together="always">
                                    <fo:inline  font-weight="bold" font-size="10pt"> Project: </fo:inline>
                                        </fo:block>
                                    </fo:table-cell>
                                    <fo:table-cell>
                                        <fo:block line-height="12pt" space-before.optimum="1.5pt" space-after.optimum="1.5pt" keep-together="always">
                                    <fo:inline font-size="10pt">
                                        <xsl:value-of select="project/name"/>
                                    </fo:inline>
                                        </fo:block>
                                    </fo:table-cell>
                                </fo:table-row>
                                <xsl:for-each select="project/summary/item">
                                    <fo:table-row>
                                        <fo:table-cell>
                                            <fo:block text-align-last="end"  line-height="12pt" space-before.optimum="1.5pt" space-after.optimum="1.5pt" keep-together="always">
                                        <fo:inline font-weight="bold" font-size="10pt">
                                            <xsl:value-of select="./@title"/>:
                                        </fo:inline>
                                            </fo:block>
                                        </fo:table-cell>

                                        <fo:table-cell>
                                            <fo:block line-height="12pt" space-before.optimum="1.5pt" space-after.optimum="1.5pt" keep-together="always">
                                        <fo:inline font-size="10pt">
                                            <xsl:value-of select="."/>
                                        </fo:inline>
                                            </fo:block>
                                        </fo:table-cell>
                                    </fo:table-row>

                                </xsl:for-each>
                            </fo:table-body>
                        </fo:table>
                        </fo:block>
                    </fo:table-cell>
                    <fo:table-cell>
                        <fo:block line-height="12pt" space-before.optimum="1.5pt" space-after.optimum="1.5pt" keep-together="always">

                        <fo:table text-align="left" table-layout="fixed">
                            <fo:table-column column-width="1in"/>
                            <fo:table-column column-width="2in"/>
                            <fo:table-body>
                                <fo:table-row>
                                    <fo:table-cell/>
                                    <fo:table-cell>
                                        <fo:block line-height="12pt" space-before.optimum="1.5pt" space-after.optimum="1.5pt" keep-together="always">
                                            <xsl:for-each select="alternate-links/link">
                                                <xsl:apply-templates select="." />
                                                <fo:inline white-space-collapse="false" text-decoration="none"><xsl:text> </xsl:text></fo:inline>
                                            </xsl:for-each>

                                        </fo:block>

                                    </fo:table-cell>
                                </fo:table-row>
                                <fo:table-row>
                                    <fo:table-cell>
                                        <fo:block text-align-last="end">
                                            <fo:inline font-weight="bold" font-size="10pt">Description: </fo:inline>
                                        </fo:block>
                                    </fo:table-cell>
                                    <fo:table-cell>
                                        <fo:block>
                                            <fo:inline font-size="10pt"><xsl:value-of select="project/description"/></fo:inline>
                                        </fo:block>
                                    </fo:table-cell>
                                </fo:table-row>


                                <fo:table-row>
                                    <fo:table-cell>
                                        <fo:block text-align-last="end">
                                            <fo:inline font-weight="bold" font-size="10pt">Organization: </fo:inline>
                                        </fo:block>
                                    </fo:table-cell>
                                    <fo:table-cell>
                                        <fo:block>
                                            <fo:inline font-size="10pt"><xsl:value-of select="project/organization"/></fo:inline>
                                        </fo:block>
                                    </fo:table-cell>
                                </fo:table-row>


                                <fo:table-row>
                                    <fo:table-cell>
                                        <fo:block text-align-last="end">
                                            <fo:inline font-weight="bold" font-size="10pt">Author: </fo:inline>
                                        </fo:block>
                                    </fo:table-cell>
                                    <fo:table-cell>
                                        <fo:block>
                                            <fo:inline font-size="10pt"><xsl:value-of select="project/author"/></fo:inline>
                                        </fo:block>
                                    </fo:table-cell>
                                </fo:table-row>


                                <fo:table-row>
                                    <fo:table-cell>
                                        <fo:block text-align-last="end">
                                            <fo:inline font-weight="bold" font-size="10pt">Report Begin: </fo:inline>
                                        </fo:block>
                                    </fo:table-cell>
                                    <fo:table-cell>
                                        <fo:block>
                                            <fo:inline font-size="10pt"><xsl:value-of select="startdate"/></fo:inline>
                                        </fo:block>
                                    </fo:table-cell>
                                </fo:table-row>

                                <fo:table-row>
                                    <fo:table-cell>
                                        <fo:block text-align-last="end">
                                            <fo:inline font-weight="bold" font-size="10pt">Report End: </fo:inline>
                                        </fo:block>
                                    </fo:table-cell>
                                    <fo:table-cell>
                                        <fo:block>
                                            <fo:inline font-size="10pt"><xsl:value-of select="enddate"/></fo:inline>
                                        </fo:block>
                                    </fo:table-cell>
                                </fo:table-row>

                                </fo:table-body>
                            </fo:table>
                        </fo:block>
                    </fo:table-cell>
                </fo:table-row>
            </fo:table-body>
        </fo:table>
        <xsl:apply-templates select="section"/>
    </xsl:template>
    <xsl:template match="section">
        <fo:block space-before.optimum="1.5pt" space-after.optimum="1.5pt" keep-together="always" line-height="32pt" font-size="16pt"><xsl:value-of select="./@title"/></fo:block>
        <fo:block xsl:use-attribute-sets="presentation">
            <xsl:apply-templates select="charts"/>
            <xsl:apply-templates select="activity"/>
            <xsl:apply-templates select="patterns"/>
        </fo:block>
    </xsl:template>

    <xsl:template match="activity">
<!--        <xsl:for-each select="page-links/link">-->
<!--            <xsl:apply-templates select="."/>-->
<!--            <fo:inline white-space-collapse="false" text-decoration="none">-->
<!--                <xsl:text> </xsl:text>-->
<!--            </fo:inline>-->
<!--        </xsl:for-each>-->



        <fo:table text-align="left" table-layout="fixed">
        <fo:table-column column-width="0.3in"/>
        <fo:table-column column-width="1.5in"/>
        <fo:table-column column-width="0.75in"/>
        <fo:table-column column-width="1.5in"/>
        <fo:table-column column-width="1.25in"/>
        <fo:table-column column-width="1.25in"/>
        <fo:table-body>
            <!-- headers -->
        <fo:table-row>
            <fo:table-cell xsl:use-attribute-sets="plainCell tableHeaderBorder"></fo:table-cell>
            <fo:table-cell xsl:use-attribute-sets="plainCell tableHeaderBorder">
                <fo:block>Date</fo:block>
            </fo:table-cell>
            <fo:table-cell xsl:use-attribute-sets="plainCell tableHeaderBorder">
                <fo:block>User</fo:block>
            </fo:table-cell>
            <fo:table-cell xsl:use-attribute-sets="plainCell tableHeaderBorder">
                <fo:block>Context</fo:block>
            </fo:table-cell>
            <fo:table-cell xsl:use-attribute-sets="plainCell tableHeaderBorder">
                <fo:block>Action</fo:block>
            </fo:table-cell>

            <fo:table-cell xsl:use-attribute-sets="plainCell tableHeaderBorder">
                <fo:block>Message</fo:block>
            </fo:table-cell>
        </fo:table-row>

        <xsl:for-each select="report-entry">
        <fo:table-row>
            <xsl:choose>
                <xsl:when test="position() mod 2 = 0">
                    <xsl:attribute name="background-color" >
                            <xsl:value-of select="$BGCOLOR_ODD"/>
                    </xsl:attribute>
                </xsl:when>
                <xsl:otherwise>
                    <xsl:attribute name="background-color">
                        <xsl:value-of select="$BGCOLOR_EVEN"/>
                    </xsl:attribute>
                </xsl:otherwise>
            </xsl:choose>
            <fo:table-cell>
                <fo:block xsl:use-attribute-sets="smallCell ">
                <xsl:apply-templates select="image"/>
                </fo:block>
            </fo:table-cell>
            <fo:table-cell>
                <fo:block xsl:use-attribute-sets="smallCell "><xsl:value-of
 select="date"/> </fo:block>
            </fo:table-cell>
            <fo:table-cell>
                <fo:block xsl:use-attribute-sets="smallCell ">
                    <xsl:value-of
                        select="author"/>
 </fo:block>
            </fo:table-cell>
            <fo:table-cell>
                <fo:block xsl:use-attribute-sets="smallCell ">

                    <xsl:if test="@item-type = 'object'">
                        <xsl:value-of
                            select="object-name"/>:
                        <xsl:value-of
                            select="type-name"/>
                    </xsl:if>
                    <xsl:if test="@item-type = 'type'">
                        <xsl:value-of
                            select="type-name"/>
                    </xsl:if>

                    <xsl:if test="@item-type = 'pattern'">
                        <xsl:value-of
                            select="pattern-name"/>
                    </xsl:if>
                    <xsl:if test="@item-type = 'project'">
                        <xsl:value-of
                            select="project"/>
                    </xsl:if>
                    <xsl:if test="@item-type = 'commandExec'">
                        <xsl:value-of
                            select="command-controller"/> &gt; <xsl:value-of
                            select="command-name"/>
                    </xsl:if>

                </fo:block>
            </fo:table-cell>
            <fo:table-cell>
                <fo:block xsl:use-attribute-sets="smallCell ">
                    <xsl:value-of
                        select="action"/>
                </fo:block>
            </fo:table-cell>

            <fo:table-cell>
                <fo:block xsl:use-attribute-sets="smallCell ">
                    <xsl:value-of
                        select="message"/>
 </fo:block>
            </fo:table-cell>
        </fo:table-row>
        </xsl:for-each>
        </fo:table-body>
        </fo:table>
    </xsl:template>

    <xsl:template match="pattern">


            <fo:table text-align="left" table-layout="fixed" margin-top="0.5in">
                <fo:table-column column-width="200pt"/>
                <fo:table-column column-width="4.0in"/>
                <fo:table-body>
                    <fo:table-row>
                        <fo:table-cell number-columns-spanned="2">
                            <fo:block xsl:use-attribute-sets="titleCell" >
                                <xsl:value-of select="summary/name"/>
                            </fo:block>
                        </fo:table-cell>
                    </fo:table-row>
                    <fo:table-row>
                        <fo:table-cell>
                            <xsl:apply-templates select="summary/image"/>
                        </fo:table-cell>
                        <fo:table-cell>
                            <fo:block line-height="12pt" space-before.optimum="1.5pt" space-after.optimum="1.5pt" keep-together="always">
                                <fo:table text-align="left" table-layout="fixed">
                                    <fo:table-column column-width="2in"/>
                                    <fo:table-column column-width="2in"/>
                                    <fo:table-body>
                                        <xsl:for-each select="summary/item">
                                            <fo:table-row>
                                                <fo:table-cell>
                                                    <fo:block text-align-last="end" line-height="12pt" space-before.optimum="1.5pt" space-after.optimum="1.5pt" keep-together="always">
                                                        <fo:inline font-weight="bold" font-size="10pt">
                                                            <xsl:value-of select="./@title"/>:
                                                        </fo:inline>
                                                    </fo:block>
                                                </fo:table-cell>

                                                <fo:table-cell>
                                                    <fo:block line-height="12pt" space-before.optimum="1.5pt" space-after.optimum="1.5pt" keep-together="always">
                                                        <fo:inline font-size="10pt">
                                                            <xsl:value-of select="."/>
                                                        </fo:inline>
                                                    </fo:block>
                                                </fo:table-cell>
                                            </fo:table-row>

                                        </xsl:for-each>
                                    </fo:table-body>
                                </fo:table>
                            </fo:block>
                        </fo:table-cell>

                    </fo:table-row>
                </fo:table-body>
            </fo:table>
            <xsl:apply-templates select="activity"/>

    </xsl:template>
    <xsl:template match="charts">
            <xsl:for-each select="chart">
                <xsl:apply-templates select="image" />
            </xsl:for-each>
    </xsl:template>
    <xsl:template match="image">
        <xsl:variable name="url">
            <xsl:choose>
                <xsl:when test="starts-with(@url,'/')">
                    <xsl:value-of select="concat($absURLBase,@url)"/>
                </xsl:when>
                <xsl:otherwise>
                    <xsl:value-of select="@url"/>
                </xsl:otherwise>
            </xsl:choose>
        </xsl:variable>
        <fo:external-graphic>
            <xsl:attribute name="width"><xsl:value-of select="@width"/>pt</xsl:attribute>
            <xsl:attribute name="height"><xsl:value-of select="@height"/>pt</xsl:attribute>
            <xsl:attribute name="src"><xsl:value-of select="$url"/></xsl:attribute>
        </fo:external-graphic>
    </xsl:template>
    <xsl:template match="link">
        <fo:inline font-size="10pt">
            <xsl:variable name="url">
                <xsl:choose>
                    <xsl:when test="starts-with(@url,'/')">
                        <xsl:value-of select="concat($absURLBase,@url)" />
                    </xsl:when>
                    <xsl:otherwise>
                        <xsl:value-of select="@url" />
                    </xsl:otherwise>
                </xsl:choose>
            </xsl:variable>
            <fo:basic-link color="#0000ff" text-decoration="underline">
                <xsl:attribute name="external-destination"><xsl:value-of select="$url"/></xsl:attribute>
                <xsl:value-of select="@name"/>
            </fo:basic-link>
        </fo:inline>
    </xsl:template>
</xsl:stylesheet>
