package com.wingedsheep.mtg.sets.definitions.drc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val OnWingsOfGold = card("On Wings of Gold") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Creatures you control that are Zombies and/or tokens get +1/+1 and have flying.\n" +
        "Whenever one or more cards leave your graveyard, create a 1/1 white Zombie creature token."

    val beneficiaries = GroupFilter(
        GameObjectFilter.Creature.youControl().withSubtype("Zombie") or GameObjectFilter.Creature.youControl().token()
    )

    staticAbility {
        ability = ModifyStats(1, 1, beneficiaries)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FLYING, beneficiaries)
    }

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Any).leaveYourGraveyard()
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Zombie"),
            colors = setOf(Color.WHITE),
            imageUri = "https://cards.scryfall.io/normal/front/4/d/4d6a4ed0-50ce-4556-a2c3-cbd7501635ec.jpg?1783907674"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "5"
        artist = "Danny Schwartz"
        flavorText = "The edge of Naktamun was once protected by Kefnet. The honored mummies who patrol it now do so in his image."
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d5e247d3-8542-4e6c-b256-5ae216eeceb0.jpg?1783907753"
    }
}
