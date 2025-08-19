package co.dn5.snailjet.app.snailcore

class MenuState(var history: List<HistoryEntry>, var expandedEntries: Set<String> = setOf()): MakesProps {

    override fun toProps(ps: PropsSerializer) {
        ps.put("expandedEntries", expandedEntries)
        ps.put("history", history)
    }

}