package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DeadBeforeSunrise = card("Dead Before Sunrise") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Until end of turn, outlaw creatures you control get +1/+0 and gain \"{T}: This creature deals " +
        "damage equal to its power to target creature.\" (Assassins, Mercenaries, Pirates, Rogues, and " +
        "Warlocks are outlaws.)"

    spell {
        val outlaws = GroupFilter(GameObjectFilter.Creature.youControl().withAnyOfSubtypes(Subtype.OUTLAW_TYPES))
        effect = Patterns.Group.modifyStatsForAll(1, 0, outlaws) then Effects.GrantActivatedAbilityToGroup(
            ability = grantedActivatedAbility {
                cost = Costs.Tap
                val creature = target(TargetFilter.Creature)
                effect = Effects.DealDamage(DynamicAmounts.powerOf(EffectTarget.Self), creature)
            },
            filter = outlaws
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "26"
        artist = "Alix Branwyn"
        flavorText = "Daniel's mistake wasn't just coming alone. It was believing his rival had done the same."
        imageUri = "https://cards.scryfall.io/normal/front/f/2/f2206ff3-f02b-4598-b14b-9db0428f5aeb.jpg?1783911966"
        ruling("2024-04-12", "If an ability refers to an outlaw or whether a player controls an outlaw, it’s referring only to permanents with one or more of the creature types specified above. Notably, it’s not referring to any spell or card not on the battlefield. However, other abilities may refer to an “outlaw spell” or “outlaw card” in a zone other than the battlefield. Those abilities refer to spells and cards with one or more of the specified creature types.")
        ruling("2024-04-12", "If a creature leaves the battlefield while the ability granted to it by Dead Before Sunrise is still on the stack, use that creature’s power as it last existed on the battlefield to determine how much damage to deal.")
        ruling("2024-04-12", "A card, spell, or permanent is an outlaw if it has the Assassin, Mercenary, Pirate, Rogue, or Warlock creature type. It doesn’t matter if it has more than one of those creature types; as long as it has at least one, it’s an outlaw.")
        ruling("2024-04-12", "Outlaw is not a creature type. If an effect asks you to choose a creature type, you can’t choose outlaw.")
    }
}
