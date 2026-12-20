package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Stonewood Invocation — Time Spiral #223
 * {3}{G}
 * Instant
 * Split second
 * Target creature gets +5/+5 and gains shroud until end of turn.
 */
val StonewoodInvocation = card("Stonewood Invocation") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Split second (As long as this spell is on the stack, players can't cast spells or " +
        "activate abilities that aren't mana abilities.)\n" +
        "Target creature gets +5/+5 and gains shroud until end of turn. (It can't be the target of spells or abilities.)"

    keywords(Keyword.SPLIT_SECOND)

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(5, 5, creature) then Effects.GrantKeyword(Keyword.SHROUD, creature)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "223"
        artist = "Pete Venters"
        flavorText = "\"Might of ancient wood and stone, Into spirit, flesh, and bone.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/b/1b300e67-04d2-4c69-b516-c5cc0a6ff2e7.jpg?1783943205"
        ruling("2021-03-19", "Casting a spell with split second won't affect spells and abilities that are already on the stack.")
        ruling("2021-03-19", "Players still get priority while a card with split second is on the stack; their options are just limited to mana abilities and certain special actions.")
        ruling("2021-03-19", "Split second doesn't stop triggered abilities from triggering, such as that of Chalice of the Void. If one does, its controller puts it on the stack and chooses targets for it, if any. Those abilities will resolve as normal.")
        ruling("2021-03-19", "After a spell with split second resolves (or otherwise leaves the stack), players may again cast spells and activate abilities before the next object on the stack resolves.")
    }
}
