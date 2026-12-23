package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HakimLoreweaver = card("Hakim, Loreweaver") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Wizard"
    power = 2
    toughness = 4
    oracleText = "Flying\n" +
        "{U}{U}: Return target Aura card from your graveyard to the battlefield attached to Hakim. " +
        "Activate only during your upkeep and only if Hakim isn't enchanted.\n" +
        "{U}{U}, {T}: Destroy all Auras attached to Hakim."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{U}{U}")
        restrictions = listOf(
            ActivationRestriction.DuringStep(Step.UPKEEP),
            ActivationRestriction.OnlyDuringYourTurn,
            ActivationRestriction.OnlyIfCondition(Conditions.Not(Conditions.SourceMatches(GameObjectFilter.Any.enchanted())))
        )
        target(TargetFilter.CardInGraveyard.ownedByYou().withSubtype(Subtype.AURA))
        effect = Effects.Pipeline {
            move(gather(CardSource.ChosenTargets), CardDestination.ToZone(Zone.BATTLEFIELD), attachTo = EffectTarget.Self)
        }
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}{U}"), Costs.Tap)
        effect = Effects.DestroyAll(GameObjectFilter.Enchantment.withSubtype(Subtype.AURA).attachedToSource())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "68"
        artist = "Alan Rabinowitz"
        imageUri = "https://cards.scryfall.io/normal/front/8/1/8192bca7-03e5-4ea1-ae77-8bc811c19417.jpg?1783947109"
        ruling("2004-10-04", "You only check if he has no Auras when activating the ability. You can use the ability multiple times in response to each other to get multiple Auras on him this way.")
        ruling("2004-10-04", "If you pick an Aura that can't legally enchant this card, then the Aura stays in the graveyard.")
    }
}
