package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Unification = card("Unification") {
    manaCost = "{3}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after III.)\n" +
        "I — The owner of up to one target creature draws two cards, then shuffles that creature into " +
        "their library.\n" +
        "II — You may put a Spacecraft card from your hand or graveyard onto the battlefield.\n" +
        "III — You and target opponent each draw two cards."

    sagaChapter(1) {
        val t = target(TargetFilter.Creature, optional = true)
        effect = Effects.DrawCards(2, EffectTarget.PlayerRef(Player.OwnerOf("that creature", t))) then Effects.ShuffleIntoLibrary(t)
    }

    sagaChapter(2) {
        effect = Effects.Pipeline {
            val ships = gather(CardSource.FromMultipleZones(
                listOf(Zone.HAND, Zone.GRAVEYARD), filter = GameObjectFilter.Any.withSubtype("Spacecraft")
            ))
            val selected = chooseUpTo(1, ships)
            move(selected, CardDestination.ToZone(Zone.BATTLEFIELD))
        }
    }

    sagaChapter(3) {
        val t = target(Targets.Opponent)
        effect = Effects.DrawCards(2) then Effects.DrawCards(2, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "107"
        artist = "Uzuri"
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1c2378fb-fb29-499e-97c2-f10f97babf7b.jpg?1793111989"
        ruling("2026-10-07", "If you don't choose a target for the first chapter ability, that ability will have no effect. No one will draw any cards.")
    }
}
