package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Storm Entity — Future Sight #122
 * {1}{R} · Creature — Elemental 1/1
 *
 * The entry count reads the whole table's cast history (`Player.Each`) as the creature enters,
 * so spells cast while it waited on the stack count too. `excludeSelf` drops Storm Entity's own
 * cast record — the replacement's context source is the entering card, which is the same entity
 * that was cast — so it never counts itself. Copies created directly on the stack leave no cast
 * record and are not counted, as the ruling requires.
 */
val StormEntity = card("Storm Entity") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental"
    power = 1
    toughness = 1
    oracleText = "Haste\n" +
        "This creature enters with a +1/+1 counter on it for each other spell cast this turn."

    keywords(Keyword.HASTE)

    // "This creature enters with a +1/+1 counter on it for each other spell cast this turn."
    replacementEffect(
        EntersWithDynamicCounters(
            counterType = CounterType.PLUS_ONE_PLUS_ONE,
            count = DynamicAmounts.spellsCastThisTurn(Player.Each, excludeSelf = true)
        )
    )

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "122"
        artist = "Lucio Parrillo"
        flavorText = "Dweldian magi don't enter the Realm of Thrones when they die. " +
            "Instead their souls are drawn to great works of magic."
        imageUri = "https://cards.scryfall.io/normal/front/1/b/1b2db053-3da0-4c3a-9b36-0eff6477540d.jpg?1783943101"
        ruling(
            "2022-12-08",
            "The number of other spells cast this turn is determined as Storm Entity enters the battlefield. " +
                "It will count spells that were cast while Storm Entity was on the stack. It will not count " +
                "copies of spells that were created directly on the stack."
        )
    }
}
