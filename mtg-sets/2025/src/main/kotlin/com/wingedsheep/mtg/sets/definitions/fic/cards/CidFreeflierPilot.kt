package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CidFreeflierPilot = card("Cid, Freeflier Pilot") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Warrior Pilot"
    power = 2
    toughness = 2
    oracleText = "Equipment and Vehicle spells you cast cost {1} less to cast.\n" +
        "Jump — During your turn, Cid has flying.\n" +
        "{2}, {T}: Return target Equipment or Vehicle card from your graveyard to your hand."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(GameObjectFilter.Any.withSubtype("Equipment") or GameObjectFilter.Any.withSubtype("Vehicle")),
            modification = CostModification.ReduceGeneric(1)
        )
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FLYING, GroupFilter.source())
        condition = Conditions.IsYourTurn
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        val t = target(TargetFilter((GameObjectFilter.Any.withSubtype("Equipment") or GameObjectFilter.Any.withSubtype("Vehicle")).ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.ReturnToHandFromGraveyard(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "Billy Christian"
        flavorText = "\"I'm Cid—that's who the hell I am! Now just let me handle it!\""
        imageUri = "https://cards.scryfall.io/normal/front/a/f/afa9e3e6-a633-46ad-b52a-48574b2f3d07.jpg?1783906369"
        ruling("2025-06-06", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying (such as a flashback cost), add any cost increases (such as kicker costs), then apply any cost reductions (such as that of Cid's first ability). The mana value of the spell is determined by only its mana cost, no matter what the total cost to cast that spell was.")
        ruling("2025-06-06", "The cost reduction applies only to generic mana in the total cost of Equipment and Vehicle spells you cast.")
    }
}
