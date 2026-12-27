package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantEffects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Missy = card("Missy") {
    manaCost = "{3}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Creature — Time Lord Rogue"
    power = 4
    toughness = 5
    oracleText = "Whenever another nonartifact creature dies, return it to the battlefield under your control face " +
        "down and tapped. It's a 2/2 Cyberman artifact creature.\n" +
        "At the beginning of your end step, each opponent faces a villainous choice — Each artifact " +
        "creature you control deals 1 damage to that opponent, or you draw a card and chaos ensues."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.nonartifact().notSourceItself()).dies()
        effect = Effects.Pipeline {
            val cards = gather(CardSource.Entity(EffectTarget.TriggeringEntity))
            move(
                cards, CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.Tapped),
                faceDown = FaceDownMode.MORPH,
                entersWith = EntersWithCharacteristics(
                    faceDownCardTypes = setOf(CardType.ARTIFACT, CardType.CREATURE),
                    addedSubtypes = setOf(Subtype("Cyberman"))
                )
            )
        }
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.ForEachPlayer(Player.EachOpponent, Effects.VillainousChoice(listOf(
            EffectChoice("Take damage from each artifact creature", Effects.ForEachInGroup(GroupFilter(GameObjectFilter.ArtifactCreature.targetPlayerControls(EffectTarget.PlayerRef(Player.ControllerOfSource))), Effects.DealDamage(1, EffectTarget.Controller, damageSource = EffectTarget.IterationEntity))),
            EffectChoice(
                "Missy’s controller draws a card and chaos ensues",
                Effects.DrawCards(1, EffectTarget.PlayerRef(Player.ControllerOfSource)) then VariantEffects.chaos(),
            )
        ), player = EffectTarget.Controller))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "8"
        artist = "Ekaterina Burmak"
        imageUri = "https://cards.scryfall.io/normal/front/2/d/2dfae7d1-c09b-47e0-92d8-49b21402207d.jpg?1783914687"
        ruling("2023-10-13", "The player who controls a face-down permanent may look at it at any time. Notably, if the cards were put on the battlefield face down from another player's library, the player that owns them does not get to look at those cards.")
        ruling("2023-10-13", "A player facing a villainous choice can always choose either option, even if one or both of the options are impossible. For example, if one of the options is to sacrifice a creature, a player who controls no creatures can still choose that option.")
        ruling("2023-10-13", "Unlike other creature types in Magic that are each only one word, the two words \"Time Lord\" represent a single creature subtype. Time Lord is the only two-word creature type.")
        ruling("2023-10-13", "If, for any reason, the face-down creature is turned face up, the effect making it a Cyberman ends. It will be whatever is printed on the card.")
        ruling("2023-10-13", "If a spell or ability requires multiple players to face a villainous choice, the result is a little different from other effects in Magic. In that case, the first player in turn order makes their choice and the action for that choice is performed before the next player makes their choice. Then each of the remaining players repeat this process in turn order.")
        ruling("2023-10-13", "Neither \"Time\" nor \"Lord\" are creature types. Some older cards were printed with the subtype \"Lord,\" but all of those cards have updated Oracle card text that removed that type.")
        ruling("2023-10-13", "Each creature turned face down this way or put onto the battlefield this way is a 2/2 Cyberman artifact creature with no name and no color.")
        ruling("2023-10-13", "If an effect instructs you to choose a creature type, you may choose Time Lord.")
        ruling("2023-10-13", "Double-faced permanents that are already on the battlefield can't be turned face down this way. However, a double-faced card can be put onto the battlefield face down from another zone this way.")
        ruling("2023-10-13", "When a player faces a villainous choice, they first choose one of the two options, then all actions in the chosen option are performed.")
        ruling("2023-10-13", "If the face-down card has a morph ability, its controller may turn it face up by paying the associated morph cost.")
    }
}
