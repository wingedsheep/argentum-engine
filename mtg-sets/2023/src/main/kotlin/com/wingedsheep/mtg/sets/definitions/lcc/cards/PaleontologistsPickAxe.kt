package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.craft
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.OnEnterRun
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.CopySourceRead
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

private val PaleontologistsPickAxeFront = card("Paleontologist's Pick-Axe") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Whenever equipped creature attacks, draw a card, then discard a card.\n" +
        "Equip {1}\n" +
        "Craft with one or more creatures {5} ({5}, Exile this artifact, Exile one or more creatures you " +
        "control and/or creature cards from your graveyard: Return this card transformed under its owner's " +
        "control. Craft only as a sorcery.)"

    triggeredAbility {
        trigger = Triggers.attached.attacks()
        effect = Effects.DrawCards(1) then Effects.Discard(1)
    }

    equipAbility("{1}")

    craft(GameObjectFilter.Creature, "{5}")

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "16"
        artist = "Ernanda Souza"
        imageUri = "https://cards.scryfall.io/normal/front/e/0/e08c0cf4-3669-4a9a-aa12-7e8fe0f063ad.jpg?1783913936"
        ruling("2023-11-10", "If a card that isn't a double-faced card becomes a copy of a card with craft, it'll stay in exile if you activate the craft ability. It won't return to the battlefield.")
        ruling("2023-11-10", "The back faces of some cards with craft refer to cards \"used to craft\" it. This refers to the cards exiled as part of the cost of the craft ability of the front face. Those cards are considered to be \"used to craft\" that permanent as long as they remain exiled and the permanent remains on the battlefield, even if the permanent's controller changes or some of its characteristics change (because of a copy effect, for example.)")
        ruling("2023-11-10", "If the materials required include multiple objects, you may exile some of them from among permanents you control and the rest from among cards in your graveyard. You don't have to choose all permanents or all cards from your graveyard.")
        ruling("2023-11-10", "You may exile tokens you control as part of the materials required. However, because they aren't cards and won't stay in exile, any abilities that refer to what you \"used to craft\" the back faces won't refer to anything.")
        ruling("2023-11-10", "Each time Dinosaur Headdress becomes attached to a creature, you choose one of the exiled creature cards used to craft it. You may choose the same card you chose the last time you had to choose.")
        ruling("2023-11-10", "If the chosen card has {X} in its mana cost, X is 0.")
        ruling("2023-11-10", "The equipped creature copies exactly what's printed on the exiled card and nothing else. It doesn't copy any information about the object the card was before it was put into exile.")
    }
}

private val PaleontologistsPickAxeBack = card("Dinosaur Headdress") {
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "When this Equipment enters, attach it to target creature you control.\n" +
        "As this Equipment becomes attached to a creature, choose an exiled creature card used to craft " +
        "this Equipment.\n" +
        "Equipped creature is a copy of the last chosen card.\n" +
        "Equip {2}"

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.AttachEquipment(t)
    }

    replacementEffect(
        OnEnterRun(
            appliesTo = EventPattern.BecomesAttachedEvent(),
            effect = Effects.Pipeline {
                val materials = gather(CardSource.CraftedMaterials)
                val choice = chooseExactly(
                    1, from = materials, filter = GameObjectFilter.Creature,
                    prompt = "Choose a creature card for the equipped creature to copy"
                )
                ifNotEmpty(choice) {
                    run(Effects.EachPermanentBecomesCopyOfTarget(
                        target = choice.asTarget,
                        affected = EffectTarget.EquippedCreature,
                        duration = Duration.WhileSourceAttachedToAffected,
                        sourceRead = CopySourceRead.CARD
                    ))
                }
            }
        )
    )

    equipAbility("{2}")

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "16"
        artist = "Ernanda Souza"
        imageUri = "https://cards.scryfall.io/normal/back/e/0/e08c0cf4-3669-4a9a-aa12-7e8fe0f063ad.jpg?1783913936"
        ruling("2023-11-10", "If a card that isn't a double-faced card becomes a copy of a card with craft, it'll stay in exile if you activate the craft ability. It won't return to the battlefield.")
        ruling("2023-11-10", "The back faces of some cards with craft refer to cards \"used to craft\" it. This refers to the cards exiled as part of the cost of the craft ability of the front face. Those cards are considered to be \"used to craft\" that permanent as long as they remain exiled and the permanent remains on the battlefield, even if the permanent's controller changes or some of its characteristics change (because of a copy effect, for example.)")
        ruling("2023-11-10", "If the materials required include multiple objects, you may exile some of them from among permanents you control and the rest from among cards in your graveyard. You don't have to choose all permanents or all cards from your graveyard.")
        ruling("2023-11-10", "You may exile tokens you control as part of the materials required. However, because they aren't cards and won't stay in exile, any abilities that refer to what you \"used to craft\" the back faces won't refer to anything.")
        ruling("2023-11-10", "Each time Dinosaur Headdress becomes attached to a creature, you choose one of the exiled creature cards used to craft it. You may choose the same card you chose the last time you had to choose.")
        ruling("2023-11-10", "If the chosen card has {X} in its mana cost, X is 0.")
        ruling("2023-11-10", "The equipped creature copies exactly what's printed on the exiled card and nothing else. It doesn't copy any information about the object the card was before it was put into exile.")
    }
}

val PaleontologistsPickAxe: CardDefinition = CardDefinition.doubleFacedPermanent(
    frontFace = PaleontologistsPickAxeFront,
    backFace = PaleontologistsPickAxeBack
)
