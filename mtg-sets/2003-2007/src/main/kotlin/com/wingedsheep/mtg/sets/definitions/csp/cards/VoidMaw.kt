package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.RedirectZoneChange
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VoidMaw = card("Void Maw") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Horror"
    power = 4
    toughness = 5
    oracleText = "Trample\n" +
        "If another creature would die, exile it instead.\n" +
        "Put a card exiled with this creature into its owner's graveyard: This creature gets +2/+2 until end of turn."

    keywords(Keyword.TRAMPLE)

    replacementEffect(
        RedirectZoneChange(
            newDestination = Zone.EXILE,
            linkToSource = true,
            appliesTo = EventPattern.ZoneChangeEvent(
                filter = GameObjectFilter.Creature.notSourceItself(),
                from = Zone.BATTLEFIELD,
                to = Zone.GRAVEYARD,
            ),
        )
    )

    activatedAbility {
        cost = Costs.PutFromExileIntoGraveyard(filter = GameObjectFilter.Any.exiledWithSource())
        effect = Effects.ModifyStats(2, 2, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "74"
        artist = "E. M. Gist"
        imageUri = "https://cards.scryfall.io/normal/front/b/a/ba464b81-2633-4422-a4b5-3593dfb7e7aa.jpg?1783943344"
        ruling("2011-06-01", "Cards exiled with Void Maw that would go to the graveyard but have that replaced by an effect such as Leyline of the Void are considered new objects. They can not be used to activate Void Maw's ability again.")
        ruling("2006-07-15", "If Void Maw and another creature would be put into the graveyard from the battlefield at the same time, Void Maw is put into your graveyard and the other creature is exiled.")
    }
}
