package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FurygaleFlocking = card("Furygale Flocking") {
    manaCost = "{8}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "This spell costs {1} less to cast for each instant and sorcery card in your graveyard.\n" +
        "For each opponent, create two 3/3 blue and red Elemental creature tokens with flying that attack " +
        "that opponent this turn if able. They gain haste until end of turn."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(
                CostReductionSource.CardsInGraveyardMatchingFilter(GameObjectFilter.InstantOrSorcery)
            )
        )
    }

    spell {
        effect = Effects.ForEachPlayer(Player.EachOpponent,
            Effects.CreateToken(
                count = 2,
                power = 3, toughness = 3,
                colors = setOf(Color.BLUE, Color.RED),
                creatureTypes = setOf("Elemental"),
                keywords = setOf(Keyword.FLYING),
                controller = EffectTarget.PlayerRef(Player.ControllerOfSource),
                imageUri = "https://cards.scryfall.io/normal/front/b/5/b5b2df9c-228f-4441-a962-46b335bb356e.jpg?1783903563"
            ) then Effects.ForEachInCollection(
                CollectionSlot.CreatedTokens,
                Effects.GrantKeyword(Keyword.HASTE, EffectTarget.IterationEntity) then
                    Effects.MarkMustAttackThisTurn(EffectTarget.IterationEntity, EffectTarget.Controller)
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "Loïc Canavaggia"
        flavorText = "Seek inspiration at your own risk."
        imageUri = "https://cards.scryfall.io/normal/front/a/9/a967af7a-03ed-4858-9c26-66f2cb706b02.jpg?1783903857"
        ruling("2026-03-20", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying, add any cost increases, then apply any cost reductions (such as that of Furygale Flocking's first ability). The mana value of the spell is determined by only its mana cost, no matter what the total cost to cast that spell was.")
        ruling("2026-03-20", "Each of the tokens must attack the appropriate player if able, not a planeswalker that player controls or a battle they protect.")
        ruling("2026-03-20", "If one of the Elemental tokens is tapped or is affected by a spell or ability that says it can't attack, then it doesn't attack.")
        ruling("2026-03-20", "If one of the tokens can't attack the appropriate player, its controller is free to have it attack any other player, planeswalker, or battle or to not attack with it. If there's a cost associated with attacking the appropriate player, its controller is free to have it attack any other player, planeswalker, or battle or not attack with it. However, if there's a cost associated with that token attacking at all, that token has to attack the appropriate player or not attack.")
    }
}
