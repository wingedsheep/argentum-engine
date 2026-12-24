package com.wingedsheep.mtg.sets.definitions.mkc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SophiaDoggedDetective = card("Sophia, Dogged Detective") {
    manaCost = "{1}{G}{W}{U}"
    colorIdentity = "WUG"
    typeLine = "Legendary Creature — Human Detective"
    power = 3
    toughness = 4
    oracleText = "When Sophia enters, create Tiny, a legendary 2/2 green Dog Detective creature token with trample.\n" +
        "{1}, Sacrifice an artifact token: Put a +1/+1 counter on each Dog you control.\n" +
        "Whenever a Dog you control deals combat damage to a player, create a Food token, then investigate."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = 1,
            creatureTypes = setOf("Dog", "Detective"),
            colors = setOf(Color.GREEN),
            keywords = setOf(Keyword.TRAMPLE),
            name = "Tiny", legendary = true,
            imageUri = "https://cards.scryfall.io/normal/front/3/0/3001822e-56ed-4090-b6c1-ca4e2e728bee.jpg?1783912614"
        )
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Sacrifice(GameObjectFilter.Artifact.token()))
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Permanent.youControl().withSubtype("Dog")), Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity))
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().withSubtype("Dog")).dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.CreateFood() then Effects.Investigate()
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "8"
        artist = "Campbell White"
        imageUri = "https://cards.scryfall.io/normal/front/d/f/df653cf9-5a99-4f81-adb4-c155a9a63226.jpg?1783913052"
        ruling("2024-02-02", "Some spells and abilities that investigate may require targets. If each target chosen is an illegal target as that spell or ability tries to resolve, it won't resolve. You won't create any Clue tokens.")
        ruling("2024-02-02", "Clue is an artifact type. Even though it appears on some cards with other permanent types, it's never a creature type, a land type, or anything but an artifact type.")
        ruling("2024-02-02", "Some abilities trigger \"whenever you sacrifice a Clue\". Those abilities trigger whenever you sacrifice a Clue for any reason, not just to activate a Clue's activated ability.")
        ruling("2024-02-02", "If an effect refers to a Clue, it means any Clue artifact, not just a Clue artifact token. For example, you can sacrifice Wrench to pay for Alquist Proft, Master Sleuth's activated ability.")
        ruling("2024-02-02", "You can't sacrifice a Clue to pay multiple costs. For example, you can't sacrifice a Clue token to activate its own ability and also to activate Alquist Proft, Master Sleuth's ability.")
        ruling("2024-11-08", "You can't sacrifice a Food to pay multiple costs. For example, you can't sacrifice a Food token to activate its own ability and also to activate Maraleaf Rider's ability.")
        ruling("2024-11-08", "Whatever you do, don't eat the delicious cards.")
        ruling("2024-11-08", "Food is an artifact type. Even though it appears on some creatures, it's never a creature type.")
    }
}
