package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ArmoryAutomaton = card("Armory Automaton") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Construct"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature enters or attacks, you may attach any number of target Equipment to it. " +
        "(Control of the Equipment doesn't change.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        targets(TargetFilter(GameObjectFilter.Artifact.withSubtype(Subtype.EQUIPMENT)), unlimited = true)
        effect = Effects.May(Effects.ForEachTarget(
            Effects.AttachTargetEquipmentToCreature(EffectTarget.ContextTarget(0), EffectTarget.Self),
        ))
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        targets(TargetFilter(GameObjectFilter.Artifact.withSubtype(Subtype.EQUIPMENT)), unlimited = true)
        effect = Effects.May(Effects.ForEachTarget(
            Effects.AttachTargetEquipmentToCreature(EffectTarget.ContextTarget(0), EffectTarget.Self),
        ))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "51"
        artist = "James Paick"
        flavorText = "With no flesh to tire or resolve to falter, the machines soon became the Academy's preferred trainers."
        imageUri = "https://cards.scryfall.io/normal/front/c/c/cc0be4ff-c346-4c22-8357-9a2383a53469.jpg?1783937081"
        ruling("2016-11-08", "An ability of an Equipment that triggers \"whenever equipped creature attacks\" triggers only if the Equipment was attached to a creature at the moment that creature was declared as an attacker, and any references to \"that creature\" in the effect refer to the creature the Equipment was attached to when the ability triggered.")
        ruling("2016-11-08", "If an Equipment an opponent controls is attached to a creature you control, any ability of that Equipment that says \"you\" refers to that opponent. However, if the Equipment says that the equipped creature has an ability, the word \"you\" in that ability refers to you, the controller of the creature.")
        ruling("2016-11-08", "You can choose to target no Equipment if you don't want to attach any to Armory Automaton. Because the ability is optional, you also don't have to attach the Equipment it targets as you resolve the ability. However, you must either attach all of the target Equipment or attach none of them.")
        ruling("2016-11-08", "The triggered ability triggers both when Armory Automaton enters the battlefield and whenever it attacks. You don't have to choose only one.")
        ruling("2016-11-08", "Armory Automaton's ability can cause an Equipment one player controls to become attached to a creature another player controls. The controller of the Equipment can pay the equip cost to attach that Equipment to a creature they control, but only any time that player could cast a sorcery. The controller of Armory Automaton can't activate equip abilities of Equipment they don't control.")
        ruling("2016-11-08", "If Armory Automaton leaves the battlefield before its ability resolves, nothing happens to any of the Equipment it targeted. If they were already attached to other creatures, they remain attached to those creatures.")
    }
}
