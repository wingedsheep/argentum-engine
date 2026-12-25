package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AuraFlux = card("Aura Flux") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Other enchantments have \"At the beginning of your upkeep, sacrifice this enchantment unless you " +
        "pay {2}.\""

    staticAbility {
        ability = GrantTriggeredAbility(
            filter = GroupFilter(GameObjectFilter.Enchantment).other(),
            ability = TriggeredAbility.create(
                trigger = Triggers.you.beginningOf(Step.UPKEEP),
                effect = Effects.PayOrSuffer(Costs.pay.Mana("{2}"), Effects.SacrificeTarget(EffectTarget.Self))
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "27"
        artist = "John Avon"
        flavorText = "To some, the Tolarian sunrise was a blinding flash; to others, a lingering glow."
        imageUri = "https://cards.scryfall.io/normal/front/a/6/a6be1542-70b8-4e97-a951-100966dc46ce.jpg?1783946249"
        ruling("2004-10-04", "If two or more Aura Fluxes are on the battlefield, they will give the text to each other. And they will cause each other enchantment to have two triggered abilities for which the player would have to pay.")
        ruling("2004-10-04", "This card adds a triggered ability to all other enchantments.")
        ruling("2004-10-04", "You choose whether to pay {2} or not on resolution. If not, then you sacrifice the enchantment.")
    }
}
