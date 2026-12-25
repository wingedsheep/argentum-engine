package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ShardOfTheVoidDragon = card("Shard of the Void Dragon") {
    manaCost = "{4}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — C'tan"
    power = 7
    toughness = 7
    oracleText = "Flying\n" +
        "Spear of the Void Dragon — Whenever this creature attacks, each opponent sacrifices a nonland " +
        "permanent of their choice.\n" +
        "Matter Absorption — Whenever an artifact is put into a graveyard from the battlefield or is put " +
        "into exile from the battlefield, put two +1/+1 counters on this creature."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Sacrifice(GameObjectFilter.NonlandPermanent, 1, EffectTarget.PlayerRef(Player.EachOpponent))
    }

    triggeredAbility {
        trigger = Triggers.or(Triggers.a(GameObjectFilter.Artifact).dies(), Triggers.a(GameObjectFilter.Artifact).leaves(to = Zone.EXILE))
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "56★"
        artist = "Alex Konstad"
        imageUri = "https://cards.scryfall.io/normal/front/0/4/04112aaa-4da1-43cf-99e9-440771ff1b9f.jpg?1783920908"
    }
}
