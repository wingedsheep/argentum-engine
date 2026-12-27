package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Esper = card("Esper") {
    colorIdentity = ""
    typeLine = "Plane — Alara"
    oracleText = "Artifact spells cost {1} less to cast.\nWhenever chaos ensues, creatures you control that are white, blue, and/or black become artifacts in addition to their other types until end of turn. Then each artifact creature you control gains vigilance, menace, and lifelink until end of turn."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.AnyCaster(GameObjectFilter.Artifact),
            modification = CostModification.ReduceGeneric(1)
        )
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        val colored = GameObjectFilter.Creature.youControl().withAnyColor(Color.WHITE, Color.BLUE, Color.BLACK)
        effect = Effects.ForEachInGroup(GroupFilter(colored)) {
            Effects.AddCardType("Artifact", it, Duration.EndOfTurn)
        } then Effects.ForEachInGroup(GroupFilter(GameObjectFilter.ArtifactCreature.youControl())) {
            Effects.GrantKeyword(Keyword.VIGILANCE, it) then
                Effects.GrantKeyword(Keyword.MENACE, it) then
                Effects.GrantKeyword(Keyword.LIFELINK, it)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "49"
        artist = "Bruce Brenneise"
        imageUri = "https://cards.scryfall.io/normal/front/f/f/ffdf27d3-80b4-4aa1-b943-d247e502d32c.jpg?1783917283"
        ruling("2023-04-14", "If there are additional costs to cast an artifact spell, or if the cost to cast a spell is increased by an effect (such as the one created by Thalia, Guardian of Thraben’s ability), apply those increases before applying cost reductions.")
        ruling("2023-04-14", "That ability can’t reduce the amount of colored mana players pay for a spell. It reduces only the generic component of that cost.")
        ruling("2023-04-14", "Esper’s first ability doesn’t change the mana cost or mana value of any artifact spell. It changes only the total cost players pay.")
        ruling("2023-04-14", "The cost reduction can apply to alternative costs such as prototype costs.")
        ruling("2023-04-14", "The set of artifact creatures affected by the chaos ability is determined as that ability resolves. Artifact creatures you begin to control later in the turn and permanents that become artifact creatures later in the turn won’t get the bonuses.")
        ruling("2023-04-14", "If a spell you cast has {X} in its mana cost, you choose the value of X before calculating the spell’s total cost. For example, if an artifact spell’s mana cost is {X}{X}, you could choose 2 as the value of X and pay {3} to cast the spell.")
    }
}
