package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.ChosenSlot
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.dsl.notingNameAs
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MagarOfTheMagicStrings = card("Magar of the Magic Strings") {
    manaCost = "{1}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Creature — Minotaur Performer"
    power = 3
    toughness = 3
    oracleText = "{1}{B}{R}: Note the name of target instant or sorcery card in your graveyard and put it onto the battlefield face down. It's a 3/3 creature with \"Whenever this creature deals combat damage to a player, you may create a copy of the card with the noted name. You may cast the copy without paying its mana cost\" and \"If this creature would leave the battlefield, exile it instead of putting it anywhere else.\""

    activatedAbility {
        cost = Costs.Mana("{1}{B}{R}")
        val spell = target(TargetFilter.InstantOrSorceryInYourGraveyard)
        val noted = ChosenSlot("notedSpell")
        val recast = grantedTriggeredAbility {
            trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
            effect = Effects.May(
                Effects.Pipeline {
                    val copy = copyCardNamed(noted)
                    ifNotEmpty(copy) {
                        run(Effects.May(Effects.CastFromCollectionWithoutPayingCost(copy), prompt = "Cast the copy for free?"))
                    }
                },
                prompt = "Copy the card with the noted name?"
            )
        }
        effect = Effects.Move(
            target = spell, destination = Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD,
            controllerOverride = EffectTarget.Controller, faceDown = FaceDownMode.HIDDEN,
            entersWith = EntersWithCharacteristics(
                power = 3, toughness = 3, faceDownTriggers = listOf(recast),
                faceDownExileOnLeave = true
            ).notingNameAs(noted)
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "171"
        artist = "Tomek Larek"
        imageUri = "https://cards.scryfall.io/normal/front/a/6/a6f2ba13-cd72-4f7a-8443-8e3962f2ac46.jpg?1783920539"
        ruling("2022-10-07", "You may look at face-down permanents you control at any time.")
        ruling("2022-10-07", "If a creature enters the battlefield as a copy of a face-down creature (or if a token is created that’s a copy of one), that copy has the same characteristics as the face-down creature (in this case, it’s a 3/3 creature with the two abilities and no other characteristics), even though the copy is face up. Importantly, the noted name is not part of the face-down creature’s copiable values, so copies of the face-down creature won’t know the noted name. If one deals combat damage to a player, its controller won’t create a copy of any card.")
        ruling("2022-10-07", "If an effect tries to “blink” a face-down instant or sorcery card—that is, exile it and then return it to the battlefield—the card is exiled and remains in exile.")
        ruling("2022-10-07", "You must ensure that your face-down spells and permanents can easily be differentiated from each other. You’re not allowed to mix up the cards that represent them on the battlefield to confuse other players. The order they entered the battlefield should remain clear. Common methods for indicating this include using markers or dice, or simply placing them in order on the battlefield. You must also track how each became face down (Magar’s ability, cast face down using the morph ability, and so on).")
        ruling("2022-10-07", "The face-down creature has no characteristics other than the ones given to it by Magar’s ability. It has no name, no mana cost, no creature types, and no abilities other than the two Magar gives it. The creature is colorless and has a mana value of 0.")
        ruling("2022-10-07", "If a face-down permanent you control leaves the battlefield, or if the game ends or you leave the game while you control it, you must reveal it to all players (even though in this case, everyone saw it before it entered).")
        ruling("2022-10-07", "There are no cards in this set that would turn a face-down instant or sorcery card on the battlefield face up, but some older cards can try to do this. If something tries to turn a face-down instant or sorcery card on the battlefield face up, reveal that card to show all players it’s an instant or sorcery card. The permanent remains on the battlefield face down. Abilities that trigger when a permanent turns face up won’t trigger, because even though you revealed the card, it never turned face up.")
    }
}
