package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheDalekEmperor = card("The Dalek Emperor") {
    manaCost = "{5}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Artifact Creature — Dalek"
    power = 6
    toughness = 6
    oracleText = "Affinity for Daleks (This spell costs {1} less to cast for each Dalek you control.)\n" +
        "Other Daleks you control have haste.\n" +
        "At the beginning of combat on your turn, each opponent faces a villainous choice — That player " +
        "sacrifices a creature of their choice, or you create a 3/3 black Dalek artifact creature token " +
        "with menace."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(CostReductionSource.Dynamic(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature.youControl().withSubtype("Dalek")).count()))
        )
    }

    staticAbility {
        ability = GrantKeyword(Keyword.HASTE, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Dalek"), excludeSelf = true))
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.ForEachPlayer(Player.EachOpponent, Effects.VillainousChoice(listOf(
            EffectChoice("Sacrifice a creature", Effects.SacrificeOwn(GameObjectFilter.Creature)),
            EffectChoice("Create a Dalek for the Emperor", Effects.CreateToken(
            power = 3, toughness = 3, count = 1,
            creatureTypes = setOf("Dalek"),
            colors = setOf(Color.BLACK),
            keywords = setOf(Keyword.MENACE),
            artifactToken = true, controller = EffectTarget.PlayerRef(Player.ControllerOfSource),
                imageUri = "https://cards.scryfall.io/normal/front/8/f/8fde90b3-cd39-4ac5-b326-9ecc3d7d0d04.jpg?1783914705"
            ))
        ), player = EffectTarget.Controller))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "120"
        artist = "Mark Tedin"
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e96e1793-cf1c-452d-9443-b0aad4475d50.jpg?1783914638"
        ruling("2023-10-13", "A player facing a villainous choice can always choose either option, even if one or both of the options are impossible. For example, if one of the options is to sacrifice a creature, a player who controls no creatures can still choose that option.")
        ruling("2023-10-13", "When a player faces a villainous choice, they first choose one of the two options, then all actions in the chosen option are performed.")
        ruling("2023-10-13", "If a spell or ability requires multiple players to face a villainous choice, the result is a little different from other effects in Magic. In that case, the first player in turn order makes their choice and the action for that choice is performed before the next player makes their choice. Then each of the remaining players repeat this process in turn order.")
    }
}
