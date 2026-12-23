package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.RepeatCondition
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Hypergenesis — Time Spiral #201
 * Sorcery (no mana cost, green color indicator)
 * Suspend 3—{1}{G}{G}
 * Starting with you, each player may put an artifact, creature, enchantment, or land card from their
 * hand onto the battlefield. Repeat this process until no one puts a card onto the battlefield.
 *
 * Each pass of the loop is one full round of players, and it repeats while anyone's card really
 * reached the battlefield: an Aura with nothing to enchant stays in hand and doesn't count.
 */
val Hypergenesis = card("Hypergenesis") {
    manaCost = ""
    colorIdentity = "G"
    colorIndicator = "G"
    typeLine = "Sorcery"
    oracleText = "Suspend 3—{1}{G}{G}\n" +
        "Starting with you, each player may put an artifact, creature, enchantment, or land card from their " +
        "hand onto the battlefield. Repeat this process until no one puts a card onto the battlefield."

    spell {
        var putThisRound: CollectionSlot? = null
        val round = Effects.Pipeline {
            putThisRound = collectFrom(Player.EachStartingWithYou) {
                val chosen = chooseUpTo(
                    1,
                    from = gather(
                        Zone.HAND,
                        filter = GameObjectFilter.ArtifactCreatureOrEnchantment or GameObjectFilter.Land
                    ),
                    chooser = Chooser.Controller,
                    prompt = "You may put an artifact, creature, enchantment, or land card from your hand " +
                        "onto the battlefield"
                )
                move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
                filter(chosen, GameObjectFilter.Any.onBattlefield())
            }
        }
        effect = Effects.RepeatWhile(
            body = round,
            repeatCondition = RepeatCondition.WhileCondition(
                Conditions.CollectionContainsMatch(checkNotNull(putThisRound))
            )
        )
    }

    keywordAbility(KeywordAbility.suspend("{1}{G}{G}", 3))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "201"
        artist = "Ron Spears"
        imageUri = "https://cards.scryfall.io/normal/front/d/a/da4d6969-e579-4b28-a76b-5a99c7488f15.jpg?1783943211"
        ruling(
            "2021-03-19",
            "The process ends when all players (starting with you) choose not to put a card onto the battlefield " +
                "during one loop of the process. It doesn't end the first time one player chooses not to put a " +
                "card onto the battlefield."
        )
        ruling(
            "2021-03-19",
            "The permanents enter the battlefield sequentially. This means that ones put onto the battlefield " +
                "earlier may affect how later ones enter and later ones may cause triggered abilities of earlier " +
                "ones to trigger, but not vice versa."
        )
        ruling(
            "2006-10-15",
            "Anything that triggers during the resolution of this will wait to be put on the stack until " +
                "everything is put onto the battlefield and resolution is complete. The player whose turn it is " +
                "will put all of their triggered abilities on the stack in any order, then each other player in " +
                "turn order will do the same. (The last ability put on the stack will be the first one that resolves.)"
        )
    }
}
