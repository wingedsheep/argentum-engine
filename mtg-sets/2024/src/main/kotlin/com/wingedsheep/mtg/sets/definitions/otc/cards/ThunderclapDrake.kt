package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ThunderclapDrake = card("Thunderclap Drake") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Drake"
    power = 2
    toughness = 1
    oracleText = "Flying\n" +
        "Instant and sorcery spells you cast cost {1} less to cast.\n" +
        "{2}{U}, Sacrifice this creature: When you next cast an instant or sorcery spell this turn, copy " +
        "it for each time you've cast your commander from the command zone this game. You may choose new " +
        "targets for the copies."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(GameObjectFilter.InstantOrSorcery),
            modification = CostModification.ReduceGeneric(1)
        )
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{U}"), Costs.SacrificeSelf)
        effect = Effects.CreateDelayedTrigger(
            trigger = Triggers.you.casts(GameObjectFilter.InstantOrSorcery),
            fireOnce = true,
            effect = Effects.CopyTargetSpell(EffectTarget.TriggeringEntity, copies = DynamicAmounts.commanderCastCount())
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "17"
        artist = "Kaitlyn McCulley"
        imageUri = "https://cards.scryfall.io/normal/front/4/8/4867e49b-ec5d-47df-bdc7-1211f97868c8.jpg?1783911967"
        ruling("2024-04-12", "The copies made by Thunderclap Drake's delayed triggered ability are created on the stack, so they're not \"cast.\"")
        ruling("2024-04-12", "If a spell that's copied has an X whose value was determined as it was cast, the copies will have the same value of X.")
        ruling("2024-04-12", "If the spell that's copied divides damage or distributes counters among a number of targets, the division and number of targets can't be changed.")
        ruling("2024-04-12", "You can't choose to pay any additional costs for the copies. However, effects based on any additional costs that were paid for the original spell are copied as though those same costs were paid for the copies too.")
        ruling("2024-04-12", "If you have multiple commanders, you'll copy the next instant or sorcery spell you cast this turn for each time you've cast either of them. For example, if you've cast one commander once and one twice, you'll copy that spell three times.")
        ruling("2024-04-12", "Thunderclap Drake's second ability can't reduce the amount of colored mana you pay for a spell. It reduces only the generic mana component of that spell's cost.")
        ruling("2024-04-12", "Thunderclap Drake's second ability doesn't change the mana cost or mana value of any spell. It changes only the total cost you pay to cast instant and sorcery spells.")
        ruling("2024-04-12", "If the spell that's copied is modal (that is, it says \"Choose one —\" or the like), the copies will have the same mode or modes. You can't choose different ones.")
        ruling("2024-04-12", "The last sentence of Thunderclap Drake's rules text was inadvertently omitted from the card. Its Oracle text has been updated to include that sentence.")
    }
}
