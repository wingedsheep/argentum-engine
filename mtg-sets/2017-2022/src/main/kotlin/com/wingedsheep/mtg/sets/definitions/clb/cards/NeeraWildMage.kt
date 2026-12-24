package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NeeraWildMage = card("Neera, Wild Mage") {
    manaCost = "{4}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Legendary Creature — Human Elf Shaman"
    power = 2
    toughness = 7
    oracleText = "Whenever you cast a spell, you may put it on the bottom of its owner's library. If you do, reveal " +
        "cards from the top of your library until you reveal a nonland card. You may cast that card " +
        "without paying its mana cost. Then put all revealed cards not cast this way on the bottom of your " +
        "library in a random order. This ability triggers only once each turn."

    triggeredAbility {
        trigger = Triggers.you.casts()
        oncePerTurn = true
        effect = Effects.May(Effects.IfYouDo(Effects.Move(EffectTarget.TriggeringEntity, Zone.LIBRARY, placement = ZonePlacement.Bottom), Effects.Pipeline {
            val (hit, cards) = gatherUntilMatch(GameObjectFilter.Nonland)
            reveal(cards)
            val played = castSpellsForFreeTracked(hit, maxCasts = 1)
            toLibraryBottom(exclude(cards, played), order = CardOrder.Random)
        }, successCriterion = SuccessCriterion.Performed(SuccessCriterion.Action.MOVED_TO_LIBRARY)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "288"
        artist = "Pauline Voss"
        imageUri = "https://cards.scryfall.io/normal/front/e/5/e5431f73-9a70-47dc-b5d4-7f43e41b878e.jpg?1783922687"
        ruling("2022-06-10", "Neera, Wild Mage has received a minor update to its Oracle text to clarify its function. Specifically, if you choose not to cast the nonland card, it will be put on the bottom of your library along with the other revealed cards.")
        ruling("2022-06-10", "You must have legal targets to cast a spell with targets, even if you intend to put it onto the bottom of your library this way.")
    }
}
