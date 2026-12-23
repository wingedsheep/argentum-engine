package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MtendaGriffin = card("Mtenda Griffin") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Griffin"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "{W}, {T}: Return this creature to its owner's hand and return target Griffin card from your " +
        "graveyard to your hand. Activate only during your upkeep."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.Tap)
        restrictions = listOf(
            ActivationRestriction.OnlyDuringYourTurn,
            ActivationRestriction.DuringStep(Step.UPKEEP)
        )
        val griffin = target(TargetFilter(
            GameObjectFilter.Any.ownedByYou().withSubtype("Griffin"), zone = Zone.GRAVEYARD
        ))
        effect = Effects.Move(EffectTarget.Self, Zone.HAND) then Effects.Move(griffin, Zone.HAND)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "28"
        artist = "Janine Johnston"
        flavorText = "\"Unlike Zhalfir, the griffin needs no council to keep harmony among its parts.\"\n—Asmira, Holy Avenger"
        imageUri = "https://cards.scryfall.io/normal/front/1/6/162dd988-0beb-48e4-9eaa-a08ddb835648.jpg?1783947119"
        ruling("2004-10-04", "Must have a Griffin in the graveyard to use this ability because it requires a target.")
    }
}
