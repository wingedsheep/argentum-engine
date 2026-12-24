package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MerchantOfVenom = card("Merchant of Venom") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Cat Warlock"
    power = 1
    toughness = 1
    oracleText = "Menace\n" +
        "When this creature enters, each player sacrifices a creature of their choice.\n" +
        "Whenever a player sacrifices a permanent, put a +1/+1 counter on this creature."

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Sacrifice(GameObjectFilter.Creature, 1, EffectTarget.PlayerRef(Player.Each))
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.sacrifices(GameObjectFilter.Permanent)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "27"
        artist = "Diana Franco"
        flavorText = "Ulna Alley is a maze of market stalls where anything can be purchased for the right price."
        imageUri = "https://cards.scryfall.io/normal/front/d/6/d60cf719-d5ce-46c3-bf92-24682b1c53bd.jpg?1783903858"
        ruling("2026-03-20", "When Merchant of Venom's second ability resolves, first the player whose turn it is chooses which creature they're going to sacrifice, then each other player in turn order does the same. Players will know the choices of previous players when making their choices. Then all chosen creatures are sacrificed by their controllers simultaneously.")
    }
}
