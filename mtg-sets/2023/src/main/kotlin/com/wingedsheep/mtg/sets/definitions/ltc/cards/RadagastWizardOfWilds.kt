package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantWard
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val RadagastWizardOfWilds = card("Radagast, Wizard of Wilds") {
    manaCost = "{2}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Avatar Wizard"
    power = 3
    toughness = 5
    oracleText = "Ward {1}\n" +
        "Beasts and Birds you control have ward {1}.\n" +
        "Whenever you cast a spell with mana value 5 or greater, choose one —\n" +
        "• Create a 3/3 green Beast creature token.\n" +
        "• Create a 2/2 blue Bird creature token with flying."

    keywordAbility(KeywordAbility.Ward(WardCost.Mana("{1}")))

    staticAbility {
        ability = GrantWard(
            WardCost.Mana("{1}"),
            GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Beast") or GameObjectFilter.Creature.youControl().withSubtype("Bird"))
        )
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.manaValueAtLeast(5))
        effect = ModalEffect.chooseOne(
            mode("Create a 3/3 green Beast") {
                effect = Effects.CreateToken(
                    power = 3, toughness = 3, count = 1,
                    creatureTypes = setOf("Beast"),
                    colors = setOf(Color.GREEN),
                    imageUri = "https://cards.scryfall.io/normal/front/c/a/ca8e8a9a-d673-4644-9eec-f4f549307d9b.jpg?1793363664"
                )
            },
            mode("Create a 2/2 blue Bird with flying") {
                effect = Effects.CreateToken(
                    power = 2, toughness = 2, count = 1,
                    creatureTypes = setOf("Bird"),
                    colors = setOf(Color.BLUE),
                    keywords = setOf(Keyword.FLYING),
                    imageUri = "https://cards.scryfall.io/normal/front/c/8/c813d283-c996-4f85-afaa-7702414a1197.jpg?1783916058"
                )
            }
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "66"
        artist = "Tomas Duchek"
        imageUri = "https://cards.scryfall.io/normal/front/9/5/9573ee62-4fdf-4fca-90e2-10a7d8161764.jpg?1783916016"
        ruling("2023-06-16", "If Radagast, Wizard of Wilds is a Beast or a Bird, it will have two instances of ward {1}.")
        ruling("2023-06-16", "A creature that is both a Beast and a Bird still only gets one instance of ward {1} from Radagast, Wizard of Wilds's first ability.")
        ruling("2023-06-16", "Radagast, Wizard of the Wilds's last triggered ability will resolve before the spell that caused it to trigger resolves. It will resolve even if the spell that caused it to trigger is countered or has otherwise left the stack.")
    }
}
