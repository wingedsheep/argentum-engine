package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.namedFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Extirpate — Planar Chaos #71
 * {B} · Instant
 *
 * Split second. Choose target card in a graveyard other than a basic land card. Search its
 * owner's graveyard, hand, and library for all cards with the same name as that card and exile
 * them. Then that player shuffles.
 *
 * Surgical Extraction's target and owner, with Counterbore's split (per the ruling): the
 * graveyard is public, so every match there — the targeted card included — is exiled; matches in
 * the hidden hand and library go through an "any number" pick, since finding them is optional.
 * Only a card you own makes this a search of your own library, which is what "whenever a player
 * searches their library" watches.
 */
val Extirpate = card("Extirpate") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Split second (As long as this spell is on the stack, players can't cast spells or " +
        "activate abilities that aren't mana abilities.)\n" +
        "Choose target card in a graveyard other than a basic land card. Search its owner's " +
        "graveyard, hand, and library for all cards with the same name as that card and exile " +
        "them. Then that player shuffles."

    keywords(Keyword.SPLIT_SECOND)

    spell {
        target(TargetFilter.CardInGraveyard.nonbasic())
        val owner = Player.OwnerOf("target card")
        effect = Effects.Pipeline {
            val targetCard = gather(CardSource.ChosenTargets)
            val cardName = storeCardName(targetCard)
            val named = GameObjectFilter.Any.namedFromVariable(cardName)
            val inGraveyard = gather(CardSource.FromZone(Zone.GRAVEYARD, player = owner, filter = named))
            val inHiddenZones = gather(
                CardSource.FromMultipleZones(
                    zones = listOf(Zone.HAND, Zone.LIBRARY),
                    player = owner,
                    filter = named
                ),
                search = true
            )
            val found = chooseAnyNumber(
                from = inHiddenZones,
                prompt = "Choose the cards with that name to exile",
                selectedLabel = "Exile"
            )
            exile(inGraveyard, owner = owner)
            exile(found, owner = owner)
            run(Effects.ShuffleLibrary(target = EffectTarget.PlayerRef(owner)))
            run(
                Effects.If(
                    Conditions.TargetMatchesFilter(GameObjectFilter.Any.ownedByYou()),
                    EmitLibrarySearchedEventEffect
                )
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "71"
        artist = "Jon Foster"
        imageUri = "https://cards.scryfall.io/normal/front/2/6/2608b5fc-3b58-4b02-aef1-35d885b16b01.jpg?1783943155"
        ruling(
            "2021-03-19",
            "Because the first step of casting a spell is to move it from the zone it's in, Extirpate can't " +
                "be used to stop a spell with flashback from being cast after its controller has announced " +
                "that they're casting it."
        )
        ruling(
            "2021-03-19",
            "You don't have to find and exile cards with the same name as the target card in its owner's " +
                "hand or library if you don't want to, but you do have to exile the cards from the " +
                "player's graveyard."
        )
        ruling(
            "2021-03-19",
            "Players still get priority while a card with split second is on the stack; their options are " +
                "just limited to mana abilities and certain special actions."
        )
        ruling(
            "2021-03-19",
            "Players may turn face-down creatures face up while a spell with split second is on the stack."
        )
        ruling(
            "2021-03-19",
            "Split second doesn't stop triggered abilities from triggering, such as that of Chalice of the " +
                "Void. If one does, its controller puts it on the stack and chooses targets for it, if any. " +
                "Those abilities will resolve as normal."
        )
        ruling(
            "2021-03-19",
            "Casting a spell with split second won't affect spells and abilities that are already on the stack."
        )
        ruling(
            "2021-03-19",
            "If the resolution of a triggered ability involves casting a spell, that spell can't be cast if " +
                "a spell with split second is on the stack."
        )
        ruling(
            "2021-03-19",
            "After a spell with split second resolves (or otherwise leaves the stack), players may again cast " +
                "spells and activate abilities before the next object on the stack resolves."
        )
    }
}
