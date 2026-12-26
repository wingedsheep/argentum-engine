package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetOther
import com.wingedsheep.sdk.scripting.targets.TargetPermanentOrPlayer

val CaptainsManeuver = card("Captain's Maneuver") {
    manaCost = "{X}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Instant"
    oracleText = "The next X damage that would be dealt to target creature, planeswalker, or player this turn is " +
        "dealt to another target creature, planeswalker, or player instead."

    spell {
        val eligible = TargetPermanentOrPlayer(permanentFilter = TargetFilter(GameObjectFilter.CreatureOrPlaneswalker))
        val shielded = target(eligible)
        val recipient = target(TargetOther(eligible))
        effect = Effects.RedirectNextDamage(
            protectedTargets = listOf(shielded),
            redirectTo = recipient,
            amount = DynamicAmounts.xValue()
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "92"
        artist = "Ben Thompson"
        flavorText = "Sisay discovered that the mirrored hull of the *Weatherlight* could be used as a defensive weapon."
        imageUri = "https://cards.scryfall.io/normal/front/f/b/fb50813c-72df-49e7-bac5-e6e247649241.jpg?1783945338"
        ruling("2004-10-04", "If the second target is no longer on the battlefield, or if the second target is no longer a creature, player, or planeswalker when the damage would be redirected, the damage is dealt to the first target as if this spell was not cast.")
        ruling("2004-10-04", "If the first target is no longer on the battlefield, then the damage will not be dealt at all, so it can’t be redirected by this ability.")
    }
}
