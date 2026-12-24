package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ExiledSpellRider

val RodOfAbsorption = card("Rod of Absorption") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Artifact"
    oracleText = "Whenever a player casts an instant or sorcery spell, exile it instead of putting it into a " +
        "graveyard as it resolves.\n" +
        "{X}, {T}, Sacrifice this artifact: You may cast any number of spells from among cards exiled with " +
        "this artifact with total mana value X or less without paying their mana costs."

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts(GameObjectFilter.InstantOrSorcery)
        effect = Effects.MarkSpellExileOnResolve(ExiledSpellRider.LINK_TO_SOURCE)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}"), Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.Pipeline {
            val spells = gather(CardSource.FromLinkedExile())
            run(Effects.CastWithTotalManaValueFromCollectionWithoutPayingCost(spells, DynamicAmounts.xValue()))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "19"
        artist = "Svetlin Velinov"
        imageUri = "https://cards.scryfall.io/normal/front/5/9/59e9e244-bb8e-4346-b06b-4af987473442.jpg?1783926252"
        ruling("2021-07-23", "When Rod of Absorption's last ability resolves, you cast as many spells with total mana value X or less from among the exiled cards as you would like in any order you choose. Cards not cast this way will remain in exile indefinitely.")
        ruling("2021-07-23", "If a spell is countered or it never resolves, Rod of Absorption will not exile it.")
        ruling("2021-07-23", "If the card has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2021-07-23", "If multiple Rods of Absorption are on the battlefield at the same time, any player casting an instant or sorcery spell will cause all of them to trigger. As the spell resolves, its controller will choose which of the Rods gets to exile it.")
        ruling("2021-07-23", "Each Rod of Absorption tracks the cards it has exiled separately. If Rod of Absorption is destroyed and then later brought back to the battlefield, it will not be able to access any of the cards that it had exiled before.")
        ruling("2021-07-23", "If you cast a spell “without paying its mana cost,” you can't choose to cast it for any alternative costs. You can, however, pay additional costs. If the card has any mandatory additional costs, you must pay those to cast the spell.")
    }
}
