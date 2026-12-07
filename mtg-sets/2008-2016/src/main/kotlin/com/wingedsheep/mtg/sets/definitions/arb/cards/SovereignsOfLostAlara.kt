package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.events.AttackPredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Sovereigns of Lost Alara — Alara Reborn #12 (canonical printing)
 * {4}{W}{U} · Creature — Spirit · 4/5
 *
 * Exalted
 * Whenever a creature you control attacks alone, you may search your library for an Aura card that
 * could enchant that creature, put it onto the battlefield attached to that creature, then shuffle.
 *
 * Exalted is engine-handled from the keyword. The second ability is Finest Hour's attacks-alone
 * trigger driving Light-Paws, Emperor's Voice's optional Aura search, with the pool narrowed by
 * `couldAttachTo(TriggeringEntity)` — each Aura's printed enchant restriction and protection read
 * against the lone attacker as it currently exists (Auratouched Mage's predicate). The Aura enters
 * through `MoveCollectionEffect.attachTo`, which names the host, so it isn't cast and doesn't target
 * (shroud doesn't stop it); if the attacker has left the battlefield, nothing could enchant it, the
 * search finds nothing, and the library is simply shuffled.
 */
val SovereignsOfLostAlara = card("Sovereigns of Lost Alara") {
    manaCost = "{4}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Creature — Spirit"
    power = 4
    toughness = 5
    oracleText = "Exalted (Whenever a creature you control attacks alone, that creature gets +1/+1 until " +
        "end of turn.)\n" +
        "Whenever a creature you control attacks alone, you may search your library for an Aura card that " +
        "could enchant that creature, put it onto the battlefield attached to that creature, then shuffle."

    keywords(Keyword.EXALTED)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).attacks(setOf(AttackPredicate.Alone))
        optional = true
        effect = Effects.Pipeline {
            val searchable = gather(
                CardSource.FromZone(
                    Zone.LIBRARY,
                    Player.You,
                    GameObjectFilter.Enchantment.withSubtype("Aura").couldAttachTo(EffectTarget.TriggeringEntity)
                ),
                search = true
            )
            val found = chooseUpTo(
                1,
                from = searchable,
                prompt = "Search for an Aura card that could enchant the attacking creature"
            )
            move(found, CardDestination.ToZone(Zone.BATTLEFIELD), attachTo = EffectTarget.TriggeringEntity)
            run(Effects.ShuffleLibrary())
            // CR 701.23 — the search happened whether or not anything was found.
            run(EmitLibrarySearchedEventEffect)
        }
        description = "Whenever a creature you control attacks alone, you may search your library for an " +
            "Aura card that could enchant that creature, put it onto the battlefield attached to that " +
            "creature, then shuffle."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "Donato Giancola"
        imageUri = "https://cards.scryfall.io/normal/front/2/d/2d2a9e7e-649f-457b-aba7-9c74c2704adf.jpg?1783942440"
        ruling(
            "2009-05-01",
            "Any Aura card you find with Sovereigns of Lost Alara's second ability must be able to enchant " +
                "the attacking creature as it currently exists. You need to check the Aura's enchant ability " +
                "as well as any effects, such as protection, that would make it illegal to attach that Aura " +
                "to the attacking creature. For example, if the attacking creature were an artifact creature " +
                "with protection from blue, you could find an Aura with \"enchant artifact,\" but you could " +
                "not find a blue Aura."
        )
        ruling(
            "2009-05-01",
            "If the attacking creature has left the battlefield by the time Sovereigns of Lost Alara's " +
                "second ability resolves, you can't put an Aura onto the battlefield this way. You may still " +
                "choose to search your library just to shuffle it."
        )
        ruling(
            "2009-05-01",
            "If you choose to search your library but no applicable Aura card is left in your deck (or you " +
                "choose not to find one), then nothing enters and you simply shuffle your library."
        )
        ruling(
            "2009-05-01",
            "The attacking creature is not targeted by either this ability or the Aura, so a creature with " +
                "shroud can be enchanted this way."
        )
    }
}
