package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Laquatus's Champion — Torment #67
 * {4}{B}{B} · Creature — Nightmare Horror · 6/3
 *
 * When this creature enters, target player loses 6 life.
 * When this creature leaves the battlefield, that player gains 6 life.
 * {B}: Regenerate this creature.
 *
 * The first two abilities are linked (CR 607.1): "that player" is whoever the enters ability targeted,
 * also while that ability is still on the stack or after it was countered.
 */
val LaquatussChampion = card("Laquatus's Champion") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Nightmare Horror"
    power = 6
    toughness = 3
    oracleText = "When this creature enters, target player loses 6 life.\n" +
        "When this creature leaves the battlefield, that player gains 6 life.\n" +
        "{B}: Regenerate this creature."

    triggeredAbility {
        trigger = Triggers.self.enters()
        linksTargetedPlayer = true
        val player = target(Targets.Player)
        effect = Effects.LoseLife(6, player)
        description = "When this creature enters, target player loses 6 life."
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.GainLife(6, EffectTarget.PlayerRef(Player.TargetedByLinkedAbility))
        description = "When this creature leaves the battlefield, that player gains 6 life."
    }

    activatedAbility {
        cost = Costs.Mana("{B}")
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "67"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/7/4/74a397bb-6910-4724-833d-7f2d92723e3b.jpg?1783945157"
        ruling(
            "2018-03-16",
            "As Laquatus's Champion's second ability resolves, the player who gains 6 life is the player who was " +
                "the target of the first ability (or, if that ability is still on the stack, the player who is " +
                "its target)."
        )
    }
}
