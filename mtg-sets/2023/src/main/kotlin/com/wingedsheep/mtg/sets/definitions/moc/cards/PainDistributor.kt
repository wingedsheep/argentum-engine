package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PainDistributor = card("Pain Distributor") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Devil Citizen"
    power = 2
    toughness = 3
    oracleText = "Menace\n" +
        "Whenever a player casts their first spell each turn, they create a Treasure token.\n" +
        "Whenever an artifact an opponent controls is put into a graveyard from the battlefield, this " +
        "creature deals 1 damage to that player."

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.anyPlayer.castsNth(1)
        effect = Effects.CreateTreasure(controller = EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Artifact.opponentControls()).dies()
        effect = Effects.DealDamage(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "33"
        artist = "Olivier Bernard"
        imageUri = "https://cards.scryfall.io/normal/front/3/a/3a3a0170-444e-4147-96b6-b14bb5649108.jpg?1783917281"
        ruling("2023-04-14", "Pain Distributor’s second ability triggers whenever a player casts their first spell each turn, not just on their own turn.")
        ruling("2023-04-14", "Pain Distributor’s ability resolves before the spell that caused it to trigger, but not before you have to pay for the original spell. You won’t be able to use the Treasure token you create to pay for it.")
        ruling("2023-04-14", "Pain Distributor has to be on the battlefield at the moment they cast their first spell. Notably, Pain Distributor’s first ability won’t trigger for you on the turn you cast it, although it may trigger if another player casts their first spell that turn after Pain Distributor is on the battlefield. If a spell causes Pain Distributor to leave the battlefield as an additional cost to cast it, the ability won’t trigger.")
    }
}
