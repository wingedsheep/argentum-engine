package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.OwnerDistribution

val GraspOfFate = card("Grasp of Fate") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, for each opponent, exile up to one target nonland permanent that " +
        "player controls until this enchantment leaves the battlefield. (Those permanents return under " +
        "their owners' control.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        targets(
            TargetFilter.NonlandPermanentOpponentControls,
            ownerDistribution = OwnerDistribution.UP_TO_ONE,
            distributeByController = true,
        )
        effect = Effects.ForEachTarget(Effects.MoveUntilSourceLeaves(EffectTarget.ContextTarget(0), Zone.EXILE))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "3"
        artist = "Tomasz Jedruszek"
        imageUri = "https://cards.scryfall.io/normal/front/4/2/42e1e595-4000-4c89-a2cd-dbaec25baa71.jpg?1783938117"
        ruling("2015-11-04", "The exiled cards return to the battlefield immediately after Grasp of Fate leaves the battlefield. Nothing happens between the two events, including state-based actions.")
        ruling("2015-11-04", "Auras attached to exiled nonland permanents will be put into their owners' graveyards. Equipment attached to exiled creatures will become unattached and remain on the battlefield. Any counters on exiled nonland permanents will cease to exist.")
        ruling("2015-11-04", "In a multiplayer game, if Grasp of Fate's owner leaves the game, the exiled cards will return to the battlefield. Because the one-shot effect that returns the cards isn't an ability that goes on the stack, it won't cease to exist along with the leaving player's spells and abilities on the stack.")
        ruling("2015-11-04", "If a token is exiled, it ceases to exist. It won't be returned to the battlefield.")
        ruling("2015-11-04", "If Grasp of Fate leaves the battlefield before its triggered ability resolves, no nonland permanents will be exiled.")
    }
}
