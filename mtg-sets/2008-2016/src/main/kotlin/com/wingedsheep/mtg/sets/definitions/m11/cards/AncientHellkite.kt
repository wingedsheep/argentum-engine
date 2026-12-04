package com.wingedsheep.mtg.sets.definitions.m11.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Ancient Hellkite
 * {4}{R}{R}{R}
 * Creature — Dragon
 * 6/6
 *
 * Flying
 * {R}: This creature deals 1 damage to target creature defending player controls.
 * Activate only if this creature is attacking.
 *
 * The attacking gate is [ActivationRestriction.OnlyIfCondition] over [Conditions.SourceIsAttacking]
 * (Forgestoker Dragon's shape). "Defending player" is the player this creature is attacking
 * (CR 802.2a), read off the source's own combat by `PlayerRef(Player.DefendingPlayer)` — Mage-Ring
 * Responder's target filter — so in multiplayer it never reaches a different defending player.
 */
val AncientHellkite = card("Ancient Hellkite") {
    manaCost = "{4}{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dragon"
    power = 6
    toughness = 6
    oracleText = "Flying\n" +
        "{R}: This creature deals 1 damage to target creature defending player controls. " +
        "Activate only if this creature is attacking."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{R}")
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.SourceIsAttacking))
        val creature = target(
            TargetFilter.Creature.targetPlayerControls(EffectTarget.PlayerRef(Player.DefendingPlayer))
        )
        effect = Effects.DealDamage(1, creature)
        description = "{R}: This creature deals 1 damage to target creature defending player controls. " +
            "Activate only if this creature is attacking."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "122"
        artist = "Jason Chan"
        flavorText = "When a dragon attacks, there are no bystanders."
        imageUri = "https://cards.scryfall.io/normal/front/9/6/96cede38-0f02-4ce0-b947-ce3d7d7c2882.jpg?1783941809"
        ruling(
            "2010-08-15",
            "After Ancient Hellkite is declared as an attacker, or is put onto the battlefield attacking, its " +
                "second ability may be activated. Unless Ancient Hellkite leaves combat, it continues to be " +
                "attacking (so its ability may still be activated) through the end of combat step."
        )
    }
}
