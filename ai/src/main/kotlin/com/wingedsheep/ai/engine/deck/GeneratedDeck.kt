package com.wingedsheep.ai.engine.deck

/**
 * A deck a generator built for a seat that didn't bring one: the library, plus the commander when
 * the format wants one.
 *
 * The two travel together because they are one decision. They used to be two: the server resolved a
 * deck list from the seat's spec and read the commander off that spec separately, so a *generated*
 * commander deck had nowhere to put the commander it picked and commander-shaped formats had to be
 * refused. Anything that can answer "what does this seat play" answers both halves here.
 *
 * [deckList] **excludes** the commander — both of them for a partner pair (CR 702.124b) — matching
 * [com.wingedsheep.sdk.model.Deck.cards] and `GameSession.addPlayer` — the commander starts in the
 * command zone, not the library (CR 903.6). Note the *wire* convention is the opposite: a submitted
 * deck list counts the commander, and the handlers strip it before game init.
 */
data class GeneratedDeck(
    /** Card names (or `Name#CollectorNumber` basic-land variants) to counts. Never the commander. */
    val deckList: Map<String, Int>,
    /** The designated commander, or null for an ordinary deck. */
    val commander: String? = null,
    /** The other half of a partner pair (CR 702.124), or null. Only meaningful beside [commander]. */
    val secondCommander: String? = null,
    /**
     * The cards this seat owns *outside the game* (CR 400.11a), name → count — what Learn and the
     * wishes fetch from. A generated sealed deck carries the rest of its pool (CR 100.4b); a
     * generated constructed deck carries a [Wishboard]. Empty for a commander deck.
     */
    val sideboard: Map<String, Int> = emptyMap(),
) {
    /** The designated commanders, in designation order: none, [commander] alone, or the pair. */
    val commanders: List<String>
        get() = if (commander == null) emptyList() else listOfNotNull(commander, secondCommander)

    /** Total cards including the commanders — the number Commander's exact-size rule counts. */
    val totalCards: Int get() = deckList.values.sum() + commanders.size

    /**
     * The deck list in *submission* form: the commanders counted in with the rest.
     *
     * That is the convention every deck-submission path uses — a lobby seat's `submittedDeck` is
     * expected to contain its commander, and the match handlers strip one copy back out at game
     * start. Two things depend on it that a bare [deckList] would get wrong: the card count the
     * lobby shows next to the seat, and a limited lobby's derived sideboard, which is `pool −
     * deck` and would otherwise put the seat's commander in its sideboard as well as its command
     * zone.
     */
    val submissionList: Map<String, Int>
        get() = commanders.fold(deckList) { list, name -> list + (name to (list[name] ?: 0) + 1) }
}
