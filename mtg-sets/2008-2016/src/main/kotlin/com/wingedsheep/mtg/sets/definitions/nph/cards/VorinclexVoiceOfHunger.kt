package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AdditionalManaOnSourceTap
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Vorinclex, Voice of Hunger
 * {6}{G}{G}
 * Legendary Creature — Phyrexian Praetor
 * 7/6
 * Trample
 * Whenever you tap a land for mana, add one mana of any type that land produced.
 * Whenever an opponent taps a land for mana, that land doesn't untap during its controller's next
 * untap step.
 *
 * The mana line is Zendikar Resurgent's triggered mana ability: [AdditionalManaOnSourceTap] over
 * lands you control with `color = null`, mirroring the produced type (colorless included). The
 * opponent line is Treasure Nabber's trigger on lands — not a mana ability, so it uses the stack —
 * granting the tapped land (the triggering entity) DOESNT_UNTAP until after its controller's next
 * untap step. It resolves even if Vorinclex has left the battlefield (ruling).
 */
val VorinclexVoiceOfHunger = card("Vorinclex, Voice of Hunger") {
    manaCost = "{6}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Phyrexian Praetor"
    power = 7
    toughness = 6
    oracleText = "Trample\n" +
        "Whenever you tap a land for mana, add one mana of any type that land produced.\n" +
        "Whenever an opponent taps a land for mana, that land doesn't untap during its controller's next untap step."

    keywords(Keyword.TRAMPLE)

    staticAbility {
        ability = AdditionalManaOnSourceTap(
            sourceFilter = GameObjectFilter.Land.youControl(),
            color = null // mirror the produced type ("any type that land produced")
        )
    }

    triggeredAbility {
        trigger = Triggers.anOpponent.tapsLandForMana()
        effect = Effects.GrantKeyword(
            AbilityFlag.DOESNT_UNTAP,
            EffectTarget.TriggeringEntity,
            Duration.UntilAfterAffectedControllersNextUntap(),
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "127"
        artist = "Karl Kopinski"
        imageUri = "https://cards.scryfall.io/normal/front/0/8/0806adab-6a08-411b-b249-e1c58ade354b.jpg?1783941297"
        ruling(
            "2017-11-17",
            "If a land you control produces multiple mana of more than one type, Vorinclex's first triggered " +
                "ability adds one mana of only one of those types. You choose which of those types it adds."
        )
        ruling(
            "2017-11-17",
            "If Vorinclex leaves the battlefield after its second ability has triggered, that ability still " +
                "resolves and the affected land won't untap during its controller's next untap step."
        )
    }
}
