package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val ZhalfirinDecoy = card("Zhalfirin Decoy") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 1
    toughness = 3
    oracleText = "{T}: Tap target creature. Activate only if you had a creature enter the battlefield under your control this turn."

    activatedAbility {
        cost = Costs.Tap
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.PermanentTypeEnteredBattlefieldThisTurn(CardType.CREATURE, Player.You)))
        val t = target(TargetFilter.Creature)
        effect = Effects.Tap(t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "39"
        artist = "Paul Scott Canavan"
        flavorText = "\"Never let them take their eyes off you.\"\n—Sidar Jabari"
        imageUri = "https://cards.scryfall.io/normal/front/b/9/b93b824c-414d-4dd5-848f-bff678a289ba.jpg?1783933151"
        ruling("2019-06-14", "Zhalfirin Decoy’s ability can be activated even if a creature entered the battlefield under your control only before Zhalfirin Decoy entered the battlefield, and even if that creature has left the battlefield.")
    }
}
