package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MogMoogleWarrior = card("Mog, Moogle Warrior") {
    manaCost = "{1}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Legendary Creature — Moogle Warrior"
    power = 1
    toughness = 2
    oracleText = "Lifelink\n" +
        "Dance — At the beginning of your end step, each player may discard a card. Each player who " +
        "discarded a card this way draws a card. If a creature card was discarded this way, you create a " +
        "1/2 white Moogle creature token with lifelink. Then if a noncreature card was discarded this way, " +
        "put a +1/+1 counter on each Moogle you control."

    keywords(Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.Pipeline {
            val (discarded, players) = forEachPlayerCollecting(Player.Each) {
                val card = chooseUpTo(1, gather(Zone.HAND), prompt = "You may discard a card")
                val player = storePlayer(onlyIf = whenMatches(card))
                discard(card)
                listOf(card, player)
            }
            run(Effects.DrawCards(1, EffectTarget.PlayerRef(players.asPlayers)))
            ifNotEmpty(discarded, GameObjectFilter.Creature) {
                run(Effects.CreateToken(
                    power = 1, toughness = 2, colors = setOf(Color.WHITE),
                    creatureTypes = setOf("Moogle"), keywords = setOf(Keyword.LIFELINK),
                    imageUri = "https://cards.scryfall.io/normal/front/2/0/20a709d5-4be5-487b-bfba-4b1821f2ebd3.jpg?1783906125"
                ))
            }
            ifNotEmpty(discarded, GameObjectFilter.Noncreature) {
                run(Effects.ForEachInGroup(
                    GroupFilter(GameObjectFilter.Permanent.youControl().withSubtype("Moogle")),
                    Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity)
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "89"
        artist = "OTUMAMI"
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e9cb8ac9-64a0-455d-a8dd-1579ee321bbd.jpg?1783906344"
        ruling("2025-06-06", "As long as at least one creature card was discarded this way, you'll create a Moogle token, and as long as at least one noncreature card was discarded this way, you'll put a +1/+1 counter on each Moogle you control. Additional creature cards discarded beyond the first won't result in additional Moogle tokens, and additional noncreature cards discarded beyond the first won't result in additional counters.")
    }
}
