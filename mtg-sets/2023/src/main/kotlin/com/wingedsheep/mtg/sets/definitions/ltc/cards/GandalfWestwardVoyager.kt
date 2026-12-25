package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GandalfWestwardVoyager = card("Gandalf, Westward Voyager") {
    manaCost = "{3}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Avatar Wizard"
    power = 5
    toughness = 5
    oracleText = "Whenever you cast a spell with mana value 5 or greater, each opponent reveals the top card of " +
        "their library. If any of those cards shares a card type with that spell, copy that spell, you may " +
        "choose new targets for the copy, and each opponent draws a card. Otherwise, you draw a card. (A " +
        "copy of a permanent spell becomes a token.)"

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.manaValueAtLeast(5))
        effect = Effects.Pipeline {
            val cards = gather(CardSource.TopOfLibrary(1, Player.EachOpponent), revealed = true)
            val matching = filter(cards, GameObjectFilter.Any.sharingCardTypeWith(EffectTarget.TriggeringEntity))
            ifNotEmpty(matching) {
                run(Effects.CopyTargetSpell(EffectTarget.TriggeringEntity, mayChooseNewTargets = true))
                run(Effects.DrawCards(1, EffectTarget.PlayerRef(Player.EachOpponent)))
            } orElse {
                run(Effects.DrawCards(1))
            }
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "6"
        artist = "Sidharth Chaturvedi"
        imageUri = "https://cards.scryfall.io/normal/front/5/6/56910251-6339-4f8b-b863-29caab4965d8.jpg?1783916038"
        ruling("2023-06-16", "The copy is created on the stack, so it's not \"cast.\" Creating the copy won't cause abilities that trigger when a player casts a spell to trigger.")
        ruling("2023-06-16", "If the spell that's copied is modal (that is, it says \"Choose one —\" or the like), the copy will have the same mode or modes. You can't choose different ones.")
        ruling("2023-06-16", "If the spell that's copied has an X whose value was determined as it was cast, the copy has the same value of X.")
        ruling("2023-06-16", "While a spell with {X} in its mana cost is on the stack, use the value of X that was chosen when it was cast to determine its mana value.")
        ruling("2023-06-16", "You can't choose to pay any additional costs for a copied spell. However, effects based on any additional costs that were paid for the original spell are copied as though those same costs were paid for the copy too.")
        ruling("2023-06-16", "The copy will have the same targets as the spell or ability it's copying unless you choose new ones. You may change any number of the targets, including all of them or none of them. If the spell is a permanent spell with targets, such as an Aura, you may also choose a new target for that spell. The new targets must be legal. If, for any target, you can't choose a new legal target, then it remains unchanged (even if the current target is illegal).")
        ruling("2023-06-16", "The triggered ability and the copy it creates will resolve before the spell that caused the ability to trigger.")
        ruling("2023-06-16", "If a permanent spell is copied, it's put onto the battlefield as a token as the spell resolves rather than putting the copy of the spell onto the battlefield. The rules that apply to a permanent spell becoming a permanent apply to a copy of a spell becoming a token.")
        ruling("2023-06-16", "Any choices made when the spell resolves won't have been made yet when it's copied. Any such choices will be made separately when the copy resolves.")
        ruling("2023-06-16", "You create only one copy, no matter how many revealed cards share a card type with the spell you cast or how many card types those cards share with the spell you cast.")
        ruling("2023-06-16", "If the spell has damage divided as it was put onto the stack, the division can't be changed, although the targets receiving that damage still can. The same is true of spells that distribute counters to targets.")
        ruling("2023-06-16", "You copy the spell you cast, not any of the revealed cards.")
        ruling("2023-06-16", "Except in some very rare cases, the card each opponent draws will be the card revealed from the top of their library.")
        ruling("2023-06-16", "The token that a resolving copy of a spell becomes isn't said to have been \"created\" and won't interact with abilities that care about tokens being created, such as that of Rosie Cotton of South Lane.")
    }
}
