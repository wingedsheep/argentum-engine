package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastFromGraveyard
import com.wingedsheep.sdk.scripting.RedirectZoneChange
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MagusOfTheWill = card("Magus of the Will") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Wizard"
    power = 3
    toughness = 3
    oracleText = "{2}{B}, {T}, Exile this creature: Until end of turn, you may play lands and cast spells from your " +
        "graveyard. If a card would be put into your graveyard from anywhere this turn, exile that card " +
        "instead."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{B}"), Costs.Tap, Costs.ExileSelf)
        effect = Effects.GrantStaticAbility(
            MayCastFromGraveyard(GameObjectFilter.Any, playsLands = true),
            EffectTarget.Controller,
        ) then Effects.GrantReplacementEffect(
            RedirectZoneChange(
                newDestination = Zone.EXILE,
                appliesTo = EventPattern.ZoneChangeEvent(
                    filter = GameObjectFilter.Any.nontoken().ownedByYou(),
                    to = Zone.GRAVEYARD,
                ),
            ),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Vincent Proce"
        flavorText = "\"These eyes have shown me the flaws of flesh.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/a/3a66dce4-3582-44f0-bb5d-3d94044b32e9.jpg?1783937088"
        ruling("2020-08-07", "Magus of the Will doesn't change when you can play the cards in your graveyard. For example, if you have a creature card without flash in your graveyard, you can cast it only during your main phase while the stack is empty.")
        ruling("2020-08-07", "You pay the costs for a card in your graveyard if you cast it. You may pay alternative costs such as overload rather than the card's mana cost.")
        ruling("2020-08-07", "You may play a land card from your graveyard only if you have an available land play.")
        ruling("2020-08-07", "Cards that would be put into your graveyard are exiled even if you didn't play them this turn, such as a nontoken creature that would die.")
        ruling("2020-08-07", "Tokens are put into your graveyard as normal (and cease to exist soon after). Abilities that trigger when a creature dies can trigger on token creatures being put into your graveyard but won't trigger on nontoken creatures being exiled instead of being put into your graveyard.")
        ruling("2020-08-07", "If another effect tries to change where a spell is put as it resolves, such as that of a rebound or buyback ability, you may choose whether to exile the card to Magus of the Will's effect or to apply the other effect.")
    }
}
