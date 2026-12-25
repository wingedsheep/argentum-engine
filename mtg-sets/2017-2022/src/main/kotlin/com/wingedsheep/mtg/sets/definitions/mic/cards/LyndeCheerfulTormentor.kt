package com.wingedsheep.mtg.sets.definitions.mic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LyndeCheerfulTormentor = card("Lynde, Cheerful Tormentor") {
    manaCost = "{1}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Creature — Human Warlock"
    power = 2
    toughness = 4
    oracleText = "Deathtouch\n" +
        "Whenever a Curse is put into your graveyard from the battlefield, return it to the battlefield " +
        "attached to you at the beginning of the next end step.\n" +
        "At the beginning of your upkeep, you may attach a Curse attached to you to one of your opponents. " +
        "If you do, draw two cards."

    keywords(Keyword.DEATHTOUCH)

    val curse = GameObjectFilter.Enchantment.withSubtype("Curse")
    triggeredAbility {
        trigger = Triggers.a(curse.ownedByYou()).dies()
        effect = Effects.Pipeline {
            val fallen = storeEntity(EffectTarget.TriggeringEntity)
            run(Effects.CreateDelayedTrigger(
                step = Step.END,
                carry = listOf(fallen),
                effect = Effects.Pipeline {
                    val card = filter(fallen, GameObjectFilter.Any.currentlyIn(Zone.GRAVEYARD))
                    move(card, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You), attachTo = EffectTarget.Controller)
                }
            ))
        }
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val attached = CardSource.AttachedTo(EffectTarget.Controller, curse)
            val chosen = chooseUpTo(1, gather(attached), prompt = "You may move a Curse to an opponent")
            ifNotEmpty(chosen) {
                run(Effects.AttachToChosenHost(chosen.asTarget, playerHosts = Player.EachOpponent))
                val moved = exclude(chosen, gather(attached))
                ifNotEmpty(moved) { run(Effects.DrawCards(2)) }
            }
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "38"
        artist = "Anna Steinbauer"
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4df484de-4d9b-4a4b-9d10-df993e36f1a8.jpg?1783925369"
        ruling("2021-09-24", "In a multiplayer game, if a player enchanted by one of your Curses leaves the game, perhaps because they have been tormented too much by Lynde, that Curse will be put into your graveyard and cause Lynde's first triggered ability to trigger.")
        ruling("2021-09-24", "Lynde's last ability doesn't target, so you can use it to attach a Curse to a player who has hexproof.")
    }
}
