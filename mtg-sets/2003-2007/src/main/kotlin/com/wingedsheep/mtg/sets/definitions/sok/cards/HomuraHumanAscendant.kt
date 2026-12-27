package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

private val HomuraHumanAscendantUpright = card("Homura, Human Ascendant") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Monk"
    power = 4
    toughness = 4
    oracleText = "Homura can't block.\n" +
        "When Homura dies, return it to the battlefield flipped."

    staticAbility {
        ability = CantBlock()
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.ReturnSelfFromGraveyardFlipped
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "103"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/8/4/84920a21-ee2a-41ac-a369-347633d10371.jpg?1783944146"
        ruling("2005-06-01", "Each Ascendant is legendary in both its unflipped and flipped forms. This means that effects that look for legendary creature cards, such as Time of Need and Captain Sisay, can find an Ascendant.")
    }
}

private val HomurasEssence = card("Homura's Essence") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Enchantment"
    power = 4
    toughness = 4
    oracleText = "Creatures you control get +2/+2 and have flying and \"{R}: This creature gets +1/+0 until end of turn.\""

    val creatures = GroupFilter(GameObjectFilter.Creature.youControl())
    staticAbility {
        ability = ModifyStats(powerBonus = 2, toughnessBonus = 2, filter = creatures)
    }
    staticAbility {
        ability = GrantKeyword(Keyword.FLYING, creatures)
    }
    staticAbility {
        ability = GrantActivatedAbility(
            ability = grantedActivatedAbility {
                cost = Costs.Mana("{R}")
                effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
            },
            filter = creatures
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "103"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/8/4/84920a21-ee2a-41ac-a369-347633d10371.jpg?1783944146"
        ruling("2005-06-01", "Each Ascendant is legendary in both its unflipped and flipped forms. This means that effects that look for legendary creature cards, such as Time of Need and Captain Sisay, can find an Ascendant.")
    }
}

val HomuraHumanAscendant: CardDefinition = CardDefinition.flipCard(
    unflipped = HomuraHumanAscendantUpright,
    flipped = HomurasEssence
)
