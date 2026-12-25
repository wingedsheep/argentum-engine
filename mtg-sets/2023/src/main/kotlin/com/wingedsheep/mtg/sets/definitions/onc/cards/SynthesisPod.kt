package com.wingedsheep.mtg.sets.definitions.onc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SynthesisPod = card("Synthesis Pod") {
    manaCost = "{3}{U/P}"
    colorIdentity = "U"
    typeLine = "Artifact"
    oracleText = "({U/P} can be paid with either {U} or 2 life.)\n" +
        "{1}{U/P}, {T}, Exile a spell you control: Target opponent reveals cards from the top of their " +
        "library until they reveal a card with mana value equal to 1 plus the exiled spell's mana value. " +
        "Exile that card, then that player shuffles. You may cast that exiled card without paying its mana " +
        "cost."

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{1}{U/P}"), Costs.Tap, Costs.ExileSpellYouControl()
        )
        val t = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val manaValue = storeNumber(DynamicAmounts.manaValueOf(EffectTarget.ExiledAsCost()) + 1)
            val (hit, seen) = gatherUntilMatch(GameObjectFilter.Any.manaValueEqualsDynamic(manaValue.amount), Player.TargetOpponent)
            reveal(seen)
            exile(hit, Player.TargetOpponent)
            run(Effects.ShuffleLibrary(t))
            castOneForFree(hit)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Campbell White"
        imageUri = "https://cards.scryfall.io/normal/front/e/0/e06d72d0-909d-4e38-85e6-52c658836c18.jpg?1783918155"
        ruling("2023-02-04", "To activate Synthesis Pod's ability, you must exile a spell you control on the stack (the only place spells exist).")
        ruling("2023-02-04", "If a spell has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2023-02-04", "If you cast a spell \"without paying its mana cost,\" you can't choose to cast it for any alternative costs. If the card has any mandatory additional costs, those must be paid to cast the card.")
        ruling("2023-02-04", "If you wish to cast the card, you do so as part of the resolution of Synthesis Pod's ability. You can't wait to cast it later. Timing rules based on a card's type are ignored.")
        ruling("2023-02-04", "The spell you exiled as part of the cost to activate Synthesis Pod's ability will remain in exile.")
    }
}
