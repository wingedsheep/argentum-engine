package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PillarTombsOfAku = card("Pillar Tombs of Aku") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "World Enchantment"
    oracleText = "At the beginning of each player's upkeep, that player may sacrifice a creature of their choice. " +
        "If that player doesn't, they lose 5 life and you sacrifice this enchantment."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        val player = EffectTarget.PlayerRef(Player.TriggeringPlayer)
        effect = Effects.PayOrSuffer(
            player = player,
            cost = Costs.pay.Sacrifice(GameObjectFilter.Creature),
            suffer = Effects.LoseLife(5, player) then Effects.SacrificeTarget(EffectTarget.Self),
            consequenceDescription = "lose 5 life and have Pillar Tombs of Aku's controller sacrifice it"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "67"
        artist = "Terese Nielsen"
        flavorText = "\"Aku, City of Hidden Graves / Aku, City of Lost Kings / Aku, welcome me.\"\n—Pillar tomb inscription"
        imageUri = "https://cards.scryfall.io/normal/front/1/5/153f93fd-4f2c-4dce-a774-4483031ed532.jpg?1783946992"
        ruling("2008-10-01", "This has the supertype world. When a world permanent enters, any world permanents that were already on the battlefield are put into their owners' graveyards. This is a state-based action called the \"world rule.\" The new world permanent stays on the battlefield. If two world permanents enter at the same time, they're both put into their owners' graveyards.")
    }
}
