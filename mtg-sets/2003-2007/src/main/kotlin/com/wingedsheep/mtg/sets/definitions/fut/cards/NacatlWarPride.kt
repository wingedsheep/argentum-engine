package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.BlockerQuota
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MustBeBlocked
import com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Nacatl War-Pride
 * {3}{G}{G}{G}
 * Creature — Cat Warrior
 * 3/3
 *
 * This creature must be blocked by exactly one creature if able.
 * Whenever this creature attacks, create X tokens that are copies of it and that are tapped and
 * attacking, where X is the number of creatures defending player controls. Exile the tokens at the
 * beginning of the next end step.
 */
val NacatlWarPride = card("Nacatl War-Pride") {
    manaCost = "{3}{G}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Cat Warrior"
    power = 3
    toughness = 3
    oracleText = "This creature must be blocked by exactly one creature if able.\n" +
        "Whenever this creature attacks, create X tokens that are copies of it and that are tapped and attacking, " +
        "where X is the number of creatures defending player controls. Exile the tokens at the beginning of the next end step."

    staticAbility {
        ability = MustBeBlocked(quota = BlockerQuota.EXACTLY_ONE)
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.CreateTokenCopyOfTarget(
            target = EffectTarget.Self,
            count = DynamicAmounts.battlefield(Player.DefendingPlayer, GameObjectFilter.Creature).count(),
            tapped = true,
            attacking = true,
            attackDefender = EnteringAttackDefender.CONTROLLER_CHOOSES,
            exileAtStep = Step.END,
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "147"
        artist = "James Kei"
        imageUri = "https://cards.scryfall.io/normal/front/4/e/4ef863d2-1e11-41cc-90d5-008bf6234565.jpg?1783943095"
        ruling("2007-05-01", "If it's impossible for Nacatl War-Pride to be blocked by exactly one creature, then the defending player may block it with multiple creatures or may leave it unblocked.")
        ruling("2007-05-01", "If Nacatl War-Pride has left the battlefield by the time the triggered ability resolves, the tokens will still enter as copies of Nacatl War-Pride.")
        ruling("2007-05-01", "If Nacatl War-Pride becomes a copy of something else after the ability triggers but before it resolves, the tokens will enter as copies of whatever the ex-Nacatl War-Pride is now. If Nacatl War-Pride became a copy of something else and then left the battlefield, the tokens will enter as copies of whatever it was copying when it last existed on the battlefield.")
        ruling("2007-05-01", "The tokens enter attacking, even if the attack couldn't legally be declared.")
        ruling("2007-05-01", "Putting an attacking creature onto the battlefield doesn't trigger \"When this creature attacks\" abilities. It also won't check attacking restrictions, costs, or requirements.")
        ruling("2007-05-01", "In a multiplayer game in which you're allowed to attack only one player each combat, the new creatures will be attacking the same player as Nacatl War-Pride. In a multiplayer game in which you may attack multiple players, you choose the player each new creature is attacking. It must be a player you're allowed to attack.")
    }
}
