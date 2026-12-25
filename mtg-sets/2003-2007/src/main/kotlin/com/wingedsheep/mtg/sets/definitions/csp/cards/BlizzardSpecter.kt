package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/** The returned permanent is the damaged player's choice on resolution, not a target. */
val BlizzardSpecter = card("Blizzard Specter") {
    manaCost = "{2}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Snow Creature — Specter"
    power = 2
    toughness = 3
    oracleText = "Flying\n" +
        "Whenever this creature deals combat damage to a player, choose one —\n" +
        "• That player returns a permanent they control to its owner's hand.\n" +
        "• That player discards a card."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Modal(
            modes = listOf(
                mode("That player returns a permanent they control to its owner's hand") {
                    effect = Effects.Pipeline(
                        descriptionOverride = "That player returns a permanent they control to its owner's hand."
                    ) {
                        val permanents = gather(
                            CardSource.BattlefieldMatching(
                                filter = GameObjectFilter.Permanent,
                                player = Player.TriggeringPlayer,
                            )
                        )
                        val returned = chooseExactly(
                            1,
                            from = permanents,
                            chooser = Chooser.TriggeringPlayer,
                            prompt = "Return a permanent you control to its owner's hand",
                            useTargetingUI = true,
                        )
                        toHand(returned, Player.TriggeringPlayer)
                    }
                },
                mode("That player discards a card") {
                    effect = Effects.Discard(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
                },
            ),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "126"
        artist = "Hideaki Takamura"
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d925746c-4bba-4d50-aeee-3a3bfd165a2e.jpg?1783943324"
        ruling("2017-11-17", "You choose the mode when you put Blizzard Specter’s triggered ability on the stack. Blizzard Specter’s second mode may be chosen even if the player’s hand is empty.")
        ruling("2017-11-17", "If Blizzard Specter’s first mode is chosen, the player who was dealt damage chooses the permanent to return to hand when the ability resolves. A permanent with hexproof or protection from black may be chosen this way.")
    }
}
