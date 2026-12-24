package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GrantSubtype
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val DuneChanter = card("Dune Chanter") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Plant Druid"
    power = 2
    toughness = 3
    oracleText = "Reach\n" +
        "Lands you control and land cards you own that aren't on the battlefield are Deserts in addition " +
        "to their other types.\n" +
        "Lands you control have \"{T}: Add one mana of any color.\"\n" +
        "{T}: Mill two cards. You gain 1 life for each land card milled this way."

    keywords(Keyword.REACH)

    staticAbility {
        ability = GrantSubtype(
            subtype = Subtype.DESERT.value,
            filter = GroupFilter(GameObjectFilter.Land.youControl()),
            ownedCardType = CardType.LAND
        )
    }

    staticAbility {
        ability = GrantActivatedAbility(
            ability = ActivatedAbility(
                id = AbilityId.next(),
                cost = Costs.Tap,
                effect = Effects.AddAnyColorMana(),
                isManaAbility = true,
                timing = TimingRule.ManaAbility
            ),
            filter = GroupFilter(GameObjectFilter.Land.youControl())
        )
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.Pipeline {
            val cards = mill(2)
            run(Effects.GainLife(filter(cards, GameObjectFilter.Land).count))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "31"
        artist = "Dmitry Burmak"
        imageUri = "https://cards.scryfall.io/normal/front/c/b/cbed084b-c0bc-4c05-9a89-ce4630f0897c.jpg?1783911963"
    }
}
