package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Twincast
 * {U}{U}
 * Instant
 * Copy target instant or sorcery spell. You may choose new targets for the copy.
 */
val Twincast = card("Twincast") {
    manaCost = "{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Copy target instant or sorcery spell. You may choose new targets for the copy."
    spell {
        val spell = target(TargetFilter.InstantOrSorcerySpellOnStack)
        effect = Effects.CopyTargetSpell(spell)
    }
    metadata {
        rarity = Rarity.RARE
        collectorNumber = "60"
        artist = "Christopher Moeller"
        flavorText = "Sometimes you have to search for inspiration, and sometimes it's right there in front of you."
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1a367559-1d84-4f6f-9e6e-ff90de420389.jpg?1783944159"
        ruling("2021-03-19", "Twincast can copy any instant or sorcery spell, not just one with targets.")
        ruling("2021-03-19", "The copy is created on the stack, so it's not \"cast.\" Abilities that trigger when a player casts a spell won't trigger. The copy will resolve before the original spell does.")
        ruling("2021-03-19", "The copy will have the same targets as the spell it's copying unless you choose new ones. You may change any number of the targets, including all of them or none of them. If, for one of the targets, you can't choose a new legal target, then it remains unchanged (even if the current target is illegal).")
        ruling("2021-03-19", "If the spell that's copied is modal (that is, it says \"Choose one —\" or the like), the copy will have the same mode. A different mode can't be chosen.")
        ruling("2021-03-19", "If the spell that's copied has an X whose value was determined as it was cast, the copy will have the same value of X.")
        ruling("2021-03-19", "If the spell has damage divided as it was cast, the division can't be changed, although the targets receiving that damage still can. The same is true of spells that distribute counters.")
        ruling("2021-03-19", "You can't choose to pay any alternative or additional costs for the copy. However, effects based on any alternative or additional costs that were paid for the original spell are copied as though those same costs were paid for the copy.")
    }
}
