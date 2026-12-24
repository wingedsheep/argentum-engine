package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DamoclesBaseSwordOfKang = card("Damocles Base, Sword of Kang") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Artifact — Vehicle"
    power = 5
    toughness = 5
    oracleText = "Flying, deathtouch\n" +
        "Whenever Damocles Base deals combat damage to a player, that player faces a villainous choice — " +
        "They sacrifice a nontoken creature of their choice, or they lose 2 life and you draw two cards.\n" +
        "Crew 3"

    keywords(Keyword.FLYING, Keyword.DEATHTOUCH)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.VillainousChoice(
            choices = listOf(
                EffectChoice("Sacrifice a nontoken creature",
                    Effects.Sacrifice(GameObjectFilter.Creature.nontoken(), 1, EffectTarget.PlayerRef(Player.TriggeringPlayer))),
                EffectChoice("Lose 2 life and the Vehicle's controller draws two cards",
                    Effects.LoseLife(2, EffectTarget.PlayerRef(Player.TriggeringPlayer)) then Effects.DrawCards(2))
            ),
            player = EffectTarget.PlayerRef(Player.TriggeringPlayer)
        )
    }

    keywordAbility(KeywordAbility.crew(3))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "42"
        artist = "Anthony Devine"
        imageUri = "https://cards.scryfall.io/normal/front/8/9/89936964-7131-4ebf-b956-9692659866c1.jpg?1783903287"
    }
}
