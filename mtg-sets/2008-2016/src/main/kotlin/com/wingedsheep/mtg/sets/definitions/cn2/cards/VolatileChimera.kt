package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.DraftField
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CopySourceRead
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.dsl.DynamicAmounts

val VolatileChimera = card("Volatile Chimera") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental Chimera"
    power = 3
    toughness = 2
    oracleText = "Before you shuffle your deck to start the game, you may reveal this card from your deck and exile three or more creature cards you drafted that aren't in your deck.\n" +
        "{1}{R}: Choose a card at random you exiled with cards named Volatile Chimera. This creature becomes a copy of that card, except it has this ability."

    draftAbility = DraftAbility.VOLATILE_CHIMERA

    activatedAbility {
        cost = Costs.Mana("{1}{R}")
        effect = Effects.Pipeline {
            val noted = GameObjectFilter.Creature.inDraftRecord(DraftAbility.VOLATILE_CHIMERA, DraftField.EXILED)
            val exiled = gather(Zone.EXILE, Player.You, noted)
            ifNotEmpty(exiled) {
                val selected = chooseRandom(DynamicAmounts.fixed(1), exiled)
                run(Effects.EachPermanentBecomesCopyOfTarget(
                    target = selected.asTarget(0),
                    affected = EffectTarget.Self,
                    sourceRead = CopySourceRead.CARD,
                    retainActivatingAbility = true
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "59"
        artist = "Mathias Kollros"
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f6d3334c-7cf6-4e50-bece-d1ce462cfce8.jpg?1783937345"
        ruling("2016-08-23", "No enters-the-battlefield abilities of the creature card Volatile Chimera is copying will trigger. Volatile Chimera was already on the battlefield.")
        ruling("2016-08-23", "After Volatile Chimera copies a creature card, that card remains in the pool of cards you can choose with the last ability.")
        ruling("2016-08-23", "Unlike the other two cards with this style of ability (Arcane Savant and Caller of the Untamed), if you have more than one Volatile Chimera in your deck, you need only reveal one of them because you can exile as many creature cards that aren't in your deck as you want, with a minimum of three. If you do reveal more than one Volatile Chimera before shuffling, you'll have to exile at least three creature cards for each of them.")
        ruling("2016-08-23", "The copy effect created by the activated ability doesn't have a duration. It will last until Volatile Chimera leaves the battlefield or another copy effect overwrites it.")
    }
}
