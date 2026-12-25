package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeSacrificed
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.references.SeatDirection
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HithlainRope = card("Hithlain Rope") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "This artifact can't be sacrificed.\n" +
        "{1}, {T}: Search your library for a basic land card, put it onto the battlefield tapped, then " +
        "shuffle. The player to your right gains control of this artifact.\n" +
        "{2}, {T}: Draw a card. The player to your right gains control of this artifact."

    staticAbility {
        ability = CantBeSacrificed(GroupFilter.source())
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.BasicLand, destination = SearchDestination.BATTLEFIELD, entersTapped = true
        ) then Effects.GiveControl(EffectTarget.Self, EffectTarget.PlayerRef(Player.Neighbor(SeatDirection.RIGHT)))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        effect = Effects.DrawCards(1) then
            Effects.GiveControl(EffectTarget.Self, EffectTarget.PlayerRef(Player.Neighbor(SeatDirection.RIGHT)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "76"
        artist = "Josu Solano"
        imageUri = "https://cards.scryfall.io/normal/front/b/b/bbe6e907-eafb-402c-8b8f-4c01fb168a0b.jpg?1783916014"
        ruling("2023-06-16", "In some formats, such as Two-Headed Giant, the player to your right might be a teammate. In that case, that teammate gains control of Hithlain Rope as either ability resolves.")
        ruling("2023-06-16", "In a two-player game, the other player is the player to your right. (They're also the player to your left. Funny how that works.)")
    }
}
