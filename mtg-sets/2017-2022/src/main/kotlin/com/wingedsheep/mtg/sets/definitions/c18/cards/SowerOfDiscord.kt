package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.events.DamagePredicate
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SowerOfDiscord = card("Sower of Discord") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Demon"
    power = 6
    toughness = 6
    oracleText = "Flying\n" +
        "As this creature enters, choose two players.\n" +
        "Whenever damage is dealt to one of the chosen players, the other chosen player also loses that " +
        "much life."

    keywords(Keyword.FLYING)

    replacementEffect(EntersWithChoice(ChoiceType.PLAYER, playerPair = true))

    triggeredAbility {
        trigger = Triggers.a().dealsDamage(
            Recipient.AnyPlayer, requires = setOf(DamagePredicate.RecipientInChosenPair),
        )
        effect = Effects.ForEachPlayer(
            CollectionSlot.TriggerCaptured.asPlayers,
            Effects.LoseLife(DynamicAmounts.triggerDamageAmount(), EffectTarget.Controller),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "19"
        artist = "Wisnu Tan"
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b111df04-7687-47f9-8ffc-5cf25bc3e9bf.jpg?1783934337"
        ruling("2018-07-13", "If Sower of Discord’s controller is dealt damage that causes them to lose the game at the same time that either of the chosen players is dealt damage, Sower of Discord’s triggered ability won’t resolve and the other chosen player won’t lose life.")
        ruling("2018-07-13", "Sower of Discord’s triggered ability causes the second player to lose life. This isn’t damage and it’s not caused by the source that dealt damage to the first player.")
        ruling("2018-07-13", "You must choose two different players. You can be one of those players.")
        ruling("2018-07-13", "If Sower of Discord is dealt lethal damage at the same time that one of the chosen players is dealt damage, its ability will cause the second player to lose life.")
    }
}
