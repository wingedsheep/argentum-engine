package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Lavalanche
 * {X}{B}{R}{G}
 * Sorcery
 *
 * Lavalanche deals X damage to target player or planeswalker and each creature that player or that
 * planeswalker's controller controls.
 *
 * Bonfire of the Damned's shape: only the player or planeswalker is targeted; the creature group is
 * the creatures the targeted player (or the targeted planeswalker's controller) controls, excluding
 * the target itself so an animated planeswalker is dealt X only once.
 */
val Lavalanche = card("Lavalanche") {
    manaCost = "{X}{B}{R}{G}"
    colorIdentity = "BRG"
    typeLine = "Sorcery"
    oracleText = "Lavalanche deals X damage to target player or planeswalker and each creature that " +
        "player or that planeswalker's controller controls."

    spell {
        val recipient = target(Targets.PlayerOrPlaneswalker)
        val creatures = GameObjectFilter.Creature.targetPlayerControls(recipient) or
            GameObjectFilter.Creature.targetPlayerControls(EffectTarget.TargetController)
        effect = Effects.DealDamage(DynamicAmounts.xValue(), recipient) then
            Patterns.Group.dealDamageToAll(
                DynamicAmounts.xValue(),
                GroupFilter(creatures, excludeTarget = true),
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "118"
        artist = "Steve Argyle"
        flavorText = "Alara's burning blood cannot be contained by mere earth and stone."
        imageUri = "https://cards.scryfall.io/normal/front/7/4/749981d6-78e7-4f53-80a8-f211e61bd532.jpg?1783942416"

        ruling("2009-05-01", "If the targeted player has become an illegal target by the time Lavalanche resolves, Lavalanche doesn't resolve. Nothing will be dealt damage.")
        ruling("2009-05-01", "Because Lavalanche doesn't target any creatures, it will deal damage to creatures with shroud. Any damage it would deal to creatures with appropriate protection abilities will still be prevented, however.")
    }
}
