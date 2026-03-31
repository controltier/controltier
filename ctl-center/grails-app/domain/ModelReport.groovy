class ModelReport extends BaseReport{
    String rptItemType

    static constraints = {
        rptItemType(nullable:false,inList:['type','object','project','pattern'])
    }
}
