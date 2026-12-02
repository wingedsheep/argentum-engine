package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Invader Parasite — New Phyrexia #87
 * {3}{R}{R} · Creature — Phyrexian Insect · Rare · 3/2
 *
 * Imprint — When this creature enters, exile target land.
 * Whenever a land an opponent controls with the same name as the exiled card enters, this creature
 * deals 2 damage to that player.
 */
val InvaderParasite = card("Invader Parasite") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Phyrexian Insect"
    power = 3
    toughness = 2
    oracleText = "Imprint — When this creature enters, exile target land.\n" +
        "Whenever a land an opponent controls with the same name as the exiled card enters, " +
        "this creature deals 2 damage to that player."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val land = target(TargetFilter.Land)
        effect = Effects.ExileLinkedToSource(land)
        description = "Imprint — When this creature enters, exile target land."
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.opponentControls()).enters()
        // A zone-change trigger's own filter can't read the linked pile; the name is checked once,
        // as the land enters.
        triggerRestriction = Conditions.EntityMatches(
            EffectTarget.TriggeringEntity,
            GameObjectFilter.Any.sharingNameWithLinkedExile()
        )
        effect = Effects.DealDamage(2, EffectTarget.ControllerOfTriggeringEntity)
        description = "Whenever a land an opponent controls with the same name as the exiled card " +
            "enters, this creature deals 2 damage to that player."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "87"
        artist = "Volkan Baǵa"
        imageUri = "https://cards.scryfall.io/normal/front/8/9/89a8c53f-2cb0-41ea-8391-c32667f17c30.jpg?1783941308"
    }
}
