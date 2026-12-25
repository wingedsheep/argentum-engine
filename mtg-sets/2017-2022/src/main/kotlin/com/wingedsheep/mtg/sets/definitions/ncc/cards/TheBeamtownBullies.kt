package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetOpponent

val TheBeamtownBullies = card("The Beamtown Bullies") {
    manaCost = "{1}{B}{R}{G}"
    colorIdentity = "BRG"
    typeLine = "Legendary Creature — Ogre Devil Warrior"
    power = 4
    toughness = 4
    oracleText = "Vigilance, haste\n" +
        "{T}: Target opponent whose turn it is puts target nonlegendary creature card from your graveyard " +
        "onto the battlefield under their control. It gains haste. Goad it. At the beginning of the next " +
        "end step, exile it. (Until your next turn, that creature attacks each combat if able and attacks " +
        "a player other than you if able.)"

    keywords(Keyword.VIGILANCE, Keyword.HASTE)

    activatedAbility {
        cost = Costs.Tap
        val opponent = target(TargetOpponent(restriction = Conditions.IsPlayersTurn(Player.Candidate)))
        val creature = target(TargetFilter(
            GameObjectFilter.Creature.nonlegendary().ownedByYou(), zone = Zone.GRAVEYARD
        ))
        effect = Effects.Move(creature, Zone.BATTLEFIELD, controllerOverride = opponent, fromZone = Zone.GRAVEYARD) then
            Effects.GrantKeyword(Keyword.HASTE, creature, Duration.Permanent) then
            Effects.Goad(creature) then
            Effects.CreateDelayedTrigger(step = Step.END, effect = Effects.Exile(creature))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "6"
        artist = "Tyler Jacobson"
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f0455a79-15f4-4ea6-87ae-263ce943cfac.jpg?1783923380"
    }
}
