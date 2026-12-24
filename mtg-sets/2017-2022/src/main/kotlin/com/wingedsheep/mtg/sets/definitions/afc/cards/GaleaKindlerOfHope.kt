package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CastSpellTypesFromTopOfLibrary
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.LookAtTopOfLibrary
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.effects.ManaSpellRider
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val GaleaKindlerOfHope = card("Galea, Kindler of Hope") {
    manaCost = "{1}{G}{W}{U}"
    colorIdentity = "WUG"
    typeLine = "Legendary Creature — Elf Knight"
    power = 4
    toughness = 4
    oracleText = "Vigilance\n" +
        "You may look at the top card of your library any time.\n" +
        "You may cast Aura and Equipment spells from the top of your library. When you cast an Equipment " +
        "spell this way, it gains \"When this Equipment enters, attach it to target creature you control.\""

    keywords(Keyword.VIGILANCE)

    staticAbility {
        ability = LookAtTopOfLibrary()
    }

    val equipment = GameObjectFilter.Artifact.withSubtype("Equipment")
    val attachOnEntry = TriggeredAbility.create(
        trigger = Triggers.self.enters(),
        targetRequirement = TargetObject(filter = TargetFilter.CreatureYouControl),
        effect = Effects.AttachEquipment(EffectTarget.ContextTarget(0))
    )

    staticAbility {
        ability = CastSpellTypesFromTopOfLibrary(
            filter = GameObjectFilter.Enchantment.withSubtype("Aura") or equipment,
            castThisWayRider = ManaSpellRider.TriggersWhenSpent(
                spellFilter = equipment,
                effect = Effects.GrantTriggeredAbility(attachOnEntry, EffectTarget.Self, Duration.Permanent)
            )
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "1"
        artist = "Johannes Voss"
        imageUri = "https://cards.scryfall.io/normal/front/1/e/1efbea01-c6a1-4380-a14f-6206c7895e48.jpg?1783926259"
        ruling("2021-07-23", "If the top card of your library changes while you're casting a spell, playing a land, or activating an ability, you can't look at the new top card until you finish doing so. This means that if you cast a spell from the top of your library, you can't look at the next card until you're done paying for that spell.")
        ruling("2021-07-23", "You can look at the top card of your library whenever you want (with one restriction; see below), even if you don't have priority. This action doesn't use the stack. Knowing what that card is becomes part of the information you have access to, just like you can look at the cards in your hand.")
        ruling("2021-07-23", "You'll still pay all costs for the spell, including additional costs. You may also pay alternative costs if any are available.")
        ruling("2021-07-23", "Galea, Kindler of Hope doesn't change when you can cast Aura and Equipment spells. Normally, this means during your main phase when the stack is empty, although flash may change this.")
    }
}
