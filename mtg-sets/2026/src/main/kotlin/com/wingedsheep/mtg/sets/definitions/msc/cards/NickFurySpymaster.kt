package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.events.AttackPredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NickFurySpymaster = card("Nick Fury, Spymaster") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Spy Hero"
    power = 4
    toughness = 4
    oracleText = "First strike\n" +
        "Whenever a creature you control attacks alone, draw a card. Then you may put a creature card with " +
        "mana value 3 or less from your hand onto the battlefield. It enters tapped and attacking and " +
        "gains indestructible until end of turn."

    keywords(Keyword.FIRST_STRIKE)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).attacks(setOf(AttackPredicate.Alone))
        effect = Effects.DrawCards(1) then Effects.Pipeline {
            val candidates = gather(CardSource.FromZone(Zone.HAND, Player.You, GameObjectFilter.Creature.manaValueAtMost(3)))
            val chosen = chooseUpTo(1, candidates, prompt = "Put a creature onto the battlefield tapped and attacking")
            val joined = moveTracked(
                chosen, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You, ZonePlacement.TappedAndAttacking),
                attackDefender = EnteringAttackDefender.CONTROLLER_CHOOSES
            )
            run(Effects.ForEachInCollection(joined, Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, EffectTarget.IterationEntity)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "603"
        artist = "Michael MacRae"
        imageUri = "https://cards.scryfall.io/normal/front/1/6/169b6c86-60f2-462b-877f-481354ef2d20.jpg?1783903081"
    }
}
