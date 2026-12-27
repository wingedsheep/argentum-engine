package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val SentinelTower = card("Sentinel Tower") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Whenever an instant or sorcery spell is cast during your turn, this artifact deals damage to any target equal to 1 plus the number of instant and sorcery spells cast before that spell this turn."

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts(GameObjectFilter.InstantOrSorcery)
        interveningIf = Conditions.IsYourTurn
        val recipient = target(Targets.Any)
        val earlier = DynamicAmounts.spellsCastThisTurn(
            player = Player.Each, filter = GameObjectFilter.InstantOrSorcery, beforeTriggeringSpell = true
        )
        effect = Effects.DealDamage(earlier + 1, recipient)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "79"
        artist = "Jung Park"
        flavorText = "The built-in obstacles force competitors to think three moves ahead."
        imageUri = "https://cards.scryfall.io/normal/front/2/5/25d9500e-a536-4f8e-bfdd-6cb08f709890.jpg?1783934852"
        ruling("2018-06-08", "For example, the first instant or sorcery spell cast during your turn causes Sentinel Tower to deal 1 damage; the second causes it to deal 2 damage, and so on.")
        ruling("2018-06-08", "You choose the target for Sentinel Tower’s ability, regardless of who cast the spell that caused it to trigger.")
        ruling("2018-06-08", "Sentinel Tower’s ability counts all instant and sorcery spells cast in the turn before the spell that caused it to trigger, even if those spells are still on the stack or have been countered.")
        ruling("2018-06-08", "Sentinel Tower’s ability resolves before the spell that caused it to trigger. It resolves even if that spell is countered.")
    }
}
