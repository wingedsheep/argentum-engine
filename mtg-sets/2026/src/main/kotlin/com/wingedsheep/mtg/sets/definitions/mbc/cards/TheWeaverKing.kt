package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheWeaverKing = card("The Weaver King") {
    manaCost = "{4}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Legendary Creature — Horror Wizard"
    power = 3
    toughness = 6
    oracleText = "Shadow (This creature can block or be blocked by only creatures with shadow.)\n" +
        "Whenever The Weaver King deals combat damage to a player, they mill that many cards. Then for " +
        "each opponent, put a creature card from that player's graveyard that was put there from their " +
        "library this turn onto the battlefield under your control."

    keywords(Keyword.SHADOW)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Patterns.Library.mill(DynamicAmounts.triggerDamageAmount(), EffectTarget.PlayerRef(Player.TriggeringPlayer)) then Effects.Pipeline {
            val creatures = collectFrom(Player.EachOpponent) {
                val graveyard = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You, GameObjectFilter.Creature.withStatePredicate(StatePredicate.PutIntoGraveyardFromLibraryThisTurn)))
                chooseExactly(1, graveyard, chooser = Chooser.SourceController)
            }
            move(creatures, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "56"
        artist = "Justin Sweet"
        imageUri = "https://cards.scryfall.io/normal/front/3/4/34390921-6fe4-463a-af1c-2aa5f0bfe82a.jpg?1792741822"
    }
}
