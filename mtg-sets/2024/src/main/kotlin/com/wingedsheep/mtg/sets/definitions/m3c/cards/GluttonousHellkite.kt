package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GluttonousHellkite = card("Gluttonous Hellkite") {
    manaCost = "{X}{X}{B}{R}{G}"
    colorIdentity = "BRG"
    typeLine = "Creature — Dragon"
    power = 3
    toughness = 3
    oracleText = "When you cast this spell, each player sacrifices X creatures. This creature enters with two +1/+1 " +
        "counters on it for each creature sacrificed this way.\n" +
        "Flying, trample"

    keywords(Keyword.FLYING, Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.Pipeline {
            val chosen = collectFrom(Player.ActivePlayerFirst) {
                val creatures = gather(CardSource.ControlledPermanents(Player.You, GameObjectFilter.Creature, forSacrifice = true))
                chooseExactly(DynamicAmounts.xValueOfTriggeringSpell(), creatures, prompt = "Choose creatures to sacrifice")
            }
            sacrifice(chosen)
            run(Effects.GrantReplacementEffect(
                EntersWithDynamicCounters(count = DynamicAmounts.distinctEntitiesIn(chosen) * 2),
                target = EffectTarget.TriggeringEntity,
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "73"
        artist = "Josiah \"Jo\" Cameron"
        flavorText = "Its maw opens, and entire species disappear."
        imageUri = "https://cards.scryfall.io/normal/front/6/3/63f6e8da-31ea-4edf-89a9-f2b7f2234d7e.jpg?1783911416"
        ruling("2024-06-07", "Use the number of creatures that were actually sacrificed this way, not the value of X, to determine the number of +1/+1 counters with which Gluttonous Hellkite should enter the battlefield.")
        ruling("2024-06-07", "Gluttonous Hellkite's triggered ability will resolve before Gluttonous Hellkite does. If Gluttonous Hellkite is countered or otherwise leaves the stack in response to that triggered ability, the triggered ability will still resolve as normal.")
    }
}
