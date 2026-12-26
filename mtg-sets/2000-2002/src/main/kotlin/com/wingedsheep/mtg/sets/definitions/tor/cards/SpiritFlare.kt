package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Spirit Flare — Torment #15
 * {3}{W} · Instant
 *
 * Tap target untapped creature you control. If you do, it deals damage equal to its power to
 * target attacking or blocking creature an opponent controls.
 * Flashback—{1}{W}, Pay 3 life.
 *
 * The tapped creature deals the damage, not this spell, so lifelink, deathtouch and protection are
 * read from that creature, and its power is read as the spell resolves.
 *
 * If the creature you control is an illegal target on resolution, nothing was tapped and no damage is
 * dealt. If only the other creature is illegal, yours still becomes tapped (CR 608.2b).
 */
val SpiritFlare = card("Spirit Flare") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Tap target untapped creature you control. If you do, it deals damage equal to its power " +
        "to target attacking or blocking creature an opponent controls.\n" +
        "Flashback—{1}{W}, Pay 3 life. (You may cast this card " +
        "from your graveyard for its flashback cost. Then exile it.)"

    spell {
        val untappedCreatureYouControl = GameObjectFilter.Creature.untapped().youControl()
        val dealer = target(TargetFilter(untappedCreatureYouControl))
        val victim = target(TargetFilter(GameObjectFilter.Creature.attackingOrBlocking().opponentControls()))
        effect = Effects.If(
            condition = Conditions.TargetMatchesFilter(untappedCreatureYouControl, dealer),
            then = Effects.Tap(dealer) then
                Effects.DealDamage(DynamicAmounts.powerOf(dealer), victim, damageSource = dealer),
        )
    }

    keywordAbility(KeywordAbility.flashback("{1}{W}", Costs.additional.PayLife(3)))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "15"
        artist = "rk post"
        imageUri = "https://cards.scryfall.io/normal/front/e/f/efdbe7c6-99ad-4c73-bffe-7bbdc6965854.jpg?1783945168"
        ruling("2004-10-04", "If either target is illegal when the spell resolves, it will do no damage.")
    }
}
