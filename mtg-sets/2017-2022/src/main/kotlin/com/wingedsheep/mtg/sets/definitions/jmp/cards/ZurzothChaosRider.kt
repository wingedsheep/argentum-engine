package com.wingedsheep.mtg.sets.definitions.jmp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ZurzothChaosRider = card("Zurzoth, Chaos Rider") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Devil"
    power = 2
    toughness = 3
    oracleText = "Whenever an opponent draws their first card each turn, if it's not their turn, you create a 1/1 " +
        "red Devil creature token with \"When this token dies, it deals 1 damage to any target.\"\n" +
        "Whenever one or more Devils you control attack one or more players, you and those players each " +
        "draw a card, then discard a card at random."

    triggeredAbility {
        trigger = Triggers.anOpponent.drawsNth(1)
        interveningIf = Conditions.Not(Conditions.IsPlayersTurn(Player.TriggeringPlayer))
        effect = Effects.CreateToken(
            power = 1, toughness = 1, colors = setOf(Color.RED), creatureTypes = setOf("Devil"),
            triggeredAbilities = listOf(
                grantedTriggeredAbility {
                    trigger = Triggers.self.dies()
                    val any = target(Targets.Any)
                    effect = Effects.DealDamage(1, any)
                }
            ),
            imageUri = "https://cards.scryfall.io/normal/front/3/e/3e78c4b8-371b-43d7-a315-fb299704aa60.jpg?1783937682"
        )
    }

    triggeredAbility {
        trigger = Triggers.you.attacks(GameObjectFilter.Creature.withSubtype("Devil").attackingAnOpponent())
        effect = Effects.Pipeline {
            // "Those players" are the ones the Devils attack, not everyone attacked this combat.
            val devils = selectAll(triggerCaptured)
            val attacked = filter(Player.EachAttackedPlayer, whenMatches(devils, GameObjectFilter.Any.attackingPlayer(EffectTarget.Controller)))
            run(Effects.DrawCards(1))
            run(Effects.ForEachPlayer(attacked.asPlayers, Effects.DrawCards(1)))
            discard(chooseRandom(1, gather(Zone.HAND)))
            forEachPlayer(attacked.asPlayers) { discard(chooseRandom(1, gather(Zone.HAND))) }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "27"
        artist = "Dmitry Burmak"
        imageUri = "https://cards.scryfall.io/normal/front/3/d/3d94b4c3-7944-41b6-8c92-78fd6e50658d.jpg?1783930501"
        ruling("2020-06-23", "If a spell or ability causes a player to put a card into their hand without specifically using the word \"draw,\" it's not a card drawn.")
        ruling("2020-06-23", "Devils you control that attack a planeswalker won't cause any player to draw or discard a card.")
        ruling("2020-06-23", "If your life total is brought to 0 or less at the same time that a Devil token is dealt lethal damage, you lose the game before its ability goes on the stack.")
    }
}
