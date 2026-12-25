package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ReduceEquipCost
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Helitrooper = card("Helitrooper") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 1
    toughness = 2
    oracleText = "Flying\n" +
        "Whenever this creature attacks, another target attacking creature gains flying until end of turn.\n" +
        "Equip abilities you activate that target this creature cost {2} less to activate."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.AttackingCreature.other())
        effect = Effects.GrantKeyword(Keyword.FLYING, t)
    }

    staticAbility {
        ability = ReduceEquipCost(2, targetFilter = GameObjectFilter.Creature.sourceItself())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "22"
        artist = "HAIKEI"
        imageUri = "https://cards.scryfall.io/normal/front/2/0/2073f387-9cdd-4184-8704-e6031c934b6d.jpg?1783906367"
        ruling("2025-06-06", "Some Equipment creature cards in other sets have reconfigure, a different ability that attaches them to a creature. Reconfigure is not an equip ability, and reconfigure costs are not reduced by Helitrooper's last ability. Equip variants or equip abilities with restrictions, like the \"equip legendary creature\" ability of Wrecking Ball Arm, are still equip abilities, and their costs will be reduced by Helitrooper's last ability. (Sure, Helitrooper isn't normally legendary, but there are ways to fix that.)")
        ruling("2025-06-06", "Helitrooper's last ability reduces only the amount of generic mana you pay for equip abilities that target Helitrooper. For example, it will reduce {2} to {0}, but it will have no effect on an equip cost of {G}.")
    }
}
