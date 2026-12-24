package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ShelobDreadWeaver = card("Shelob, Dread Weaver") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Spider Demon"
    power = 3
    toughness = 3
    oracleText = "Whenever a nontoken creature an opponent controls dies, exile it.\n" +
        "{2}{B}, Put a creature card exiled with Shelob into its owner's graveyard: Put two +1/+1 counters " +
        "on Shelob. Draw a card.\n" +
        "{X}{1}{B}: Put target creature card with mana value X exiled with Shelob onto the battlefield " +
        "tapped under your control."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.nontoken().opponentControls()).dies()
        effect = Effects.Move(EffectTarget.TriggeringEntity, Zone.EXILE, fromZone = Zone.GRAVEYARD, linkToSource = true)
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{2}{B}"),
            Costs.PutFromExileIntoGraveyard(filter = GameObjectFilter.Creature.exiledWithSource())
        )
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, EffectTarget.Self) then Effects.DrawCards(1)
    }

    activatedAbility {
        cost = Costs.Mana("{X}{1}{B}")
        val t = target(TargetFilter(GameObjectFilter.Creature.manaValueEqualsX().exiledWithSource(), zone = Zone.EXILE))
        effect = Effects.Move(
            t, Zone.BATTLEFIELD, placement = ZonePlacement.Tapped,
            controllerOverride = EffectTarget.Controller, fromZone = Zone.EXILE
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "29"
        artist = "Warren Mahy"
        imageUri = "https://cards.scryfall.io/normal/front/8/3/83944c19-6f9b-4043-9eeb-1a4ca452f698.jpg?1783916030"
        ruling("2023-06-16", "Cards exiled with Shelob, Dread Weaver that would go to the graveyard but have that replaced by an effect such as Leyline of the Void are considered new objects. They are no longer considered to have been exiled with Shelob, Dread Weaver for the purposes of its activated abilities.")
        ruling("2023-06-16", "If Shelob, Dread Weaver and a nontoken creature an opponent controls die at the same time, the opponent's creature will be exiled.")
    }
}
