/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.perftests.shortforms.request

import io.gatling.core.Predef._
import io.gatling.http.Predef._
import io.gatling.http.request.builder.HttpRequestBuilder
import io.gatling.commons.validation._
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.concurrent.ThreadLocalRandom

object AuthRequest extends ShortformsPerformanceTestBase {

  val getAuthPage: HttpRequestBuilder =
    http("[GET] gg-sign-in")
      .get(baseUrlAuthLoginStub + "/auth-login-stub/gg-sign-in")
      .disableFollowRedirect
      .check(status.is(200))
      .check(
        css("input[name=csrfToken]", "value")
          .saveAs("csrfToken")
      )

  val postAuthPage: HttpRequestBuilder =
    http("[POST] gg-sign-in")
      .post(baseUrlAuthLoginStub + "/auth-login-stub/gg-sign-in")
      .disableFollowRedirect
      .formParamMap(
        Map(
          "redirectionUrl" -> shortformsSA1StartUrl,
          "credentialStrength" -> "strong",
          "confidenceLevel" -> "250",
          "affinityGroup" -> "Individual",
          "authorityId" -> "",
          "csrfToken" -> "#{csrfToken}",
          "nino" -> "NM772208B",
        )
      )
      .check(status.is(303))
      .check(header("Location").is(shortformsSA1StartUrl))

  private def randomValidDate(): (String, String, String) = {
    val startDate = LocalDate.of(1906, 1, 3)
    val endDate = LocalDate.now().minusYears(15).minusMonths(9)

    val daysBetween = ChronoUnit.DAYS.between(startDate, endDate)

    val randomDays =
      ThreadLocalRandom.current().nextLong(daysBetween + 1)

    val randomDate = startDate.plusDays(randomDays)

    (
      randomDate.getDayOfMonth.toString,
      randomDate.getMonthValue.toString,
      randomDate.getYear.toString
    )
  }

  val getStartPage: HttpRequestBuilder =
    http("[GET] SA1 Start Page")
      .get(shortformsSA1StartUrl + "/start")
      .check(status.is(200))
      .check(css("input[name=csrfToken]", "value").saveAs("csrfToken"))

  val clickStart: HttpRequestBuilder =
    http("[POST] Click Start")
      .post(shortformsSA1StartUrl + "/start")
      .formParam("csrfToken", "#{csrfToken}")
      .check(status.is(303))
      .check(
        header("Location")
          .transform { loc =>
            println("Location = " + loc)
            loc.split("/name/").last
          }
          .saveAs("journeyId")
      )

  val getFirstAndLastNamePage: HttpRequestBuilder =
    http("[GET] What is your name page")
      .get(shortformsSA1StartUrl + "/name/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("GET URL = " + url); url
      }))
      .check(status.is(200))

  def postFirstAndLastNamePage(first: String, last: String): HttpRequestBuilder =
    http("[POST] What is your name page")
      .post(shortformsSA1StartUrl + "/name/#{journeyId}")
      .formParam("firstName", first)
      .formParam("lastName", last)
      .formParam("csrfToken", "#{csrfToken}")
      .check(currentLocation.transform(url => {
        println("Name Page URL = " + url); url
      }))
      .check(status.is(303))

  val getAddPreviousLastNamePage: HttpRequestBuilder =
    http("[GET] Do you have a previous last name page")
      .get(shortformsSA1StartUrl + "/previous-last-name/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Previous Last Name Page URL = " + url); url
      }))
      .check(status.is(200))
      .check(css("input[name=csrfToken]", "value").saveAs("csrfToken"))

  def postAddPreviousLastNamePage(option: String): HttpRequestBuilder =
    http("[post] Do you have a previous last name Page")
      .post(shortformsSA1StartUrl + "/previous-last-name/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Previous Last Name Page URL = " + url); url
      }))
      .formParam("value", option)
      .formParam("csrfToken", "#{csrfToken}")
      .check(status.is(303))

  val getDateOfBirthPage: HttpRequestBuilder =
    http("[GET] What is your date of birth Page")
      .get(shortformsSA1StartUrl + "/date-of-birth/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Date of Birth Page URL = " + url); url
      }))
      .check(status.is(200))
      .check(css("input[name=csrfToken]", "value").saveAs("csrfToken"))

  def postDateOfBirthPage: HttpRequestBuilder = {
    val (day, month, year) = randomValidDate()
    http("[post] What is your date of birth Page")
      .post(shortformsSA1StartUrl + "/date-of-birth/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Date of Birth Page URL = " + url); url
      }))
      .formParam("dateOfBirth.day", day)
      .formParam("dateOfBirth.month", month)
      .formParam("dateOfBirth.year", year)
      .formParam("csrfToken", "#{csrfToken}")
      .check(status.is(303))
  }

  val getContactDetailsPage: HttpRequestBuilder =
    http("[GET] What are your contact details page")
      .get(shortformsSA1StartUrl + "/contact-details/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Contact Details Page URL = " + url); url
      }))
      .check(status.is(200))
      .check(css("input[name=csrfToken]", "value").saveAs("csrfToken"))

  def postContactDetailsPage(email: String, phone: String): HttpRequestBuilder =
    http("[post] What are your contact details page")
      .post(shortformsSA1StartUrl + "/contact-details/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Contact Details Page URL = " + url); url
      }))
      .formParam("emailAddress", email)
      .formParam("phoneNumber", phone)
      .formParam("csrfToken", "#{csrfToken}")
      .check(status.is(303))

  val AlsJourneyIdPattern = """/lookup-address/([0-9a-fA-F\-]{36})""".r

  val getAddressRedirect: HttpRequestBuilder =
    http("[GET] Address (redirect to lookup service)")
      .get(shortformsSA1StartUrl + "/address/#{journeyId}")
      .check(status.is(303))
      .check(header("Location").transform(loc => {
        println("Address Location = " + loc); loc
      }))
      .check(
        header("Location")
          .transformOption(locOpt =>
            locOpt.flatMap(loc => AlsJourneyIdPattern.findFirstMatchIn(loc).map(_.group(1))).success
          )
          .saveAs("alsJourneyId")
      )
      .check(header("Location").transform(loc => {
        println("Address New Location = " + loc); loc
      }))


  val getAddressLookupBegin: HttpRequestBuilder =
    http("[GET] Address Lookup Begin")
      .get(shortformsAddressLookUpUrl + "/#{alsJourneyId}/begin")
      .check(status.is(303))
      .check(header("Location").transform(loc => {
        println("ALS Begin Location = " + loc); loc
      }))

  val getAddressLookupCountryPicker: HttpRequestBuilder =
    http("[GET] What is the country or territory of your home address Page")
      .get(shortformsAddressLookUpUrl + "/#{alsJourneyId}/country-picker")
      .check(status.is(200))
      .check(css("input[name=csrfToken]", "value").saveAs("alsCsrfToken"))

  def postAddressLookupCountryPicker(country: String): HttpRequestBuilder =
    http("[post] What is the country or territory of your home address Page")
      .post(shortformsAddressLookUpUrl + "/#{alsJourneyId}/country-picker")
      .check(currentLocation.transform(url => {
        println("Select Address Country Page URL = " + url); url
      }))
      .formParam("countryCode", country)
      .formParam("csrfToken", "#{csrfToken}")
      .check(status.is(303))

  val getManuallyEnterAddressPage: HttpRequestBuilder =
    http("[GET] What is your address page")
      .get(shortformsAddressLookUpUrl + "/#{alsJourneyId}/edit")
      .check(currentLocation.transform(url => {
        println("Enter Address Page URL = " + url); url
      }))
      .check(status.is(200))
      .check(css("input[name=csrfToken]", "value").saveAs("csrfToken"))

  def postManuallyEnterAddressPage(
                                    addressLine1: String,
                                    addressLine2: String,
                                    addressLine3: String,
                                    town: String,
                                    postalCode: String,
                                    country: String
                                  ): HttpRequestBuilder =
    http("[post] What is your address page")
      .post(shortformsAddressLookUpUrl + "/#{alsJourneyId}/edit")
      .formParam("line1", addressLine1)
      .formParam("line2", addressLine2)
      .formParam("line3", addressLine3)
      .formParam("town", town)
      .formParam("postcode", postalCode)
      .formParam("countryCode", country)
      .formParam("csrfToken", "#{csrfToken}")
      .check(status.is(303))

  val getReviewAddress: HttpRequestBuilder =
    http("[GET] Review your address Page")
      .get(shortformsAddressLookUpUrl + "/#{alsJourneyId}/confirm")
      .check(currentLocation.transform(url => {
        println("Review Address Page URL = " + url); url
      }))
      .check(status.is(200))
      .check(css("input[name=csrfToken]", "value").saveAs("csrfToken"))

  val postReviewAddress: HttpRequestBuilder =
    http("[post] Review your address Page")
      .post(shortformsAddressLookUpUrl + "/#{alsJourneyId}/confirm")
      .check(currentLocation.transform(url => {
        println("Review Address Page URL = " + url); url
      }))
      .disableFollowRedirect
      .formParam("csrfToken", "#{csrfToken}")
      .check(status.is(303))
      .check(headerRegex("Location", "[?&]id=([^&]+)").saveAs("id"))

  val getAddressDateMovedPage: HttpRequestBuilder =
    http("[GET] When did you move to your address page")
      .get(shortformsSA1StartUrl + "/move-address/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Address Moved Date Page URL = " + url); url
      }))
      .check(status.is(200))
      .check(css("input[name=csrfToken]", "value").saveAs("csrfToken"))

  def postAddressDateMovedPage: HttpRequestBuilder = {
    val (day, month, year) = randomValidDate()
    http("[post] When did you move to your address page")
      .post(shortformsSA1StartUrl + "/move-address/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Address Moved Date Page URL = " + url); url
      }))
      .formParam("moveAddressDate.day", day)
      .formParam("moveAddressDate.month", month)
      .formParam("moveAddressDate.year", year)
      .formParam("csrfToken", "#{csrfToken}")
      .check(status.is(303))
  }

  val getAddNinoPage: HttpRequestBuilder =
    http("[GET] Do you have a National Insurance number page")
      .get(shortformsSA1StartUrl + "/ni-number/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Add Nino Page URL = " + url); url
      }))
      .check(status.is(200))
      .check(css("input[name=csrfToken]", "value").saveAs("csrfToken"))

  def postAddNinoPage(option: String): HttpRequestBuilder =
    http("[post] Do you have a National Insurance number page")
      .post(shortformsSA1StartUrl + "/ni-number/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Add Nino Page URL = " + url); url
      }))
      .formParam("value", option)
      .formParam("csrfToken", "#{csrfToken}")
      .check(status.is(303))

  val getNoNinoReasonPage: HttpRequestBuilder =
    http("[GET] Why do you not have a National Insurance number page")
      .get(shortformsSA1StartUrl + "/no-ni-number/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("No Nino Reason Page URL = " + url); url
      }))
      .check(status.is(200))
      .check(css("input[name=csrfToken]", "value").saveAs("csrfToken"))

  def postNoNinoReasonPage(reason: String): HttpRequestBuilder =
    http("[POST] Current Page")
      .post(shortformsSA1StartUrl + "/no-ni-number/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("No Nino Reason Page URL = " + url); url
      }))
      .formParam("value", reason)
      .formParam("csrfToken", "#{csrfToken}")
      .disableFollowRedirect
      .check(status.is(303))
      .check(header("Location").saveAs("nextUrl"))

  val getEnterNinoNumberPage: HttpRequestBuilder =
    http("[GET] What is your National Insurance number page")
      .get(shortformsSA1StartUrl + "/enter-ni-number/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Enter Nino Number Page URL = " + url); url
      }))
      .check(status.is(200))
      .check(css("input[name=csrfToken]", "value").saveAs("csrfToken"))

  def postEnterNinoNumberPage(option: String): HttpRequestBuilder =
    http("[post] Do you have a National Insurance number page")
      .post(shortformsSA1StartUrl + "/enter-ni-number/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Enter Nino Number Page URL = " + url); url
      }))
      .formParam("value", option)
      .formParam("csrfToken", "#{csrfToken}")
      .check(status.is(303))

  val getTaxReturnReasonsPage: HttpRequestBuilder =
    http("[GET] Why do you need to complete a tax return page")
      .get(shortformsSA1StartUrl + "/why-tax-return/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Tax Return Reasons Page URL = " + url); url
      }))
      .check(status.is(200))
      .check(css("input.govuk-checkboxes__input", "value").findAll.saveAs("checkboxValues"))
      .check(css("input[name=csrfToken]", "value").saveAs("csrfToken"))

  def postTaxReturnPage(): HttpRequestBuilder =
    http("[POST] Why do you need to complete a tax return page")
      .post(shortformsSA1StartUrl + "/why-tax-return/#{journeyId}")
      .formParam("csrfToken", "#{csrfToken}")
      .formParam("value[]", session => session("checkboxValues").as[Seq[String]].last)
      .check(status.is(303))
      .check(header("Location").transform(loc => {
        println("Tax Return Reasons Page URL = " + loc); loc
      }))

  val getOtherTaxReasonPage: HttpRequestBuilder =
    http("[GET] Other reason page")
      .get(shortformsSA1StartUrl + "/date-other-reason/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Other Tax Reasons Page URL = " + url); url
      }))
      .check(status.is(200))
      .check(css("input[name=csrfToken]", "value").saveAs("csrfToken"))

  def postOtherTaxReasonDatePage(reason: String): HttpRequestBuilder =
    http("[post] Other reason page")
      .post(shortformsSA1StartUrl + "/date-other-reason/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Other Tax Reasons Page URL = " + url); url
      }))
      .formParam("reason", reason)
      .formParam("reasonDate.day", _ => randomValidDate()._1.toString)
      .formParam("reasonDate.month", _ => randomValidDate()._2.toString)
      .formParam("reason" +
        "Date.year", _ => randomValidDate()._3.toString).formParam("csrfToken", "#{csrfToken}")
      .check(status.is(303))

  val getCheckAnswersPage: HttpRequestBuilder =
    http("[GET] Check answers page")
      .get(shortformsSA1StartUrl + "/check-answers/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Check Answers Page URL = " + url); url
      }))
      .check(status.is(200))
      .check(css("input[name=csrfToken]", "value").saveAs("csrfToken"))

  val getChangeFirstLastName: HttpRequestBuilder =
    http("[GET] Change What is your name page")
      .get(shortformsSA1StartUrl + "/name/change/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Change Name Page URL = " + url); url
      }))
      .check(status.is(200))

  def postChangeFirstLastName(first: String, last: String): HttpRequestBuilder =
    http("[POST] Change What is your name page")
      .post(shortformsSA1StartUrl + "/name/change/#{journeyId}")
      .formParam("firstName", first)
      .formParam("lastName", last)
      .formParam("csrfToken", "#{csrfToken}")
      .check(currentLocation.transform(url => {
        println("Name Page URL = " + url); url
      }))
      .check(status.is(303))

  val getChangeAddPreviousLastName: HttpRequestBuilder =
    http("[GET] Change Do you have a previous last name page")
      .get(shortformsSA1StartUrl + "/previous-last-name/change/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Change Previous Last Name Page URL = " + url); url
      }))
      .check(status.is(200))
      .check(css("input[name=csrfToken]", "value").saveAs("csrfToken"))

  def postChangeAddPreviousLastName(option: String): HttpRequestBuilder =
    http("[post] Change Do you have a previous last name Page")
      .post(shortformsSA1StartUrl + "/previous-last-name/change/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Change Previous Last Name Page URL = " + url); url
      }))
      .formParam("value", option)
      .formParam("csrfToken", "#{csrfToken}")
      .check(status.is(303))

  val getChangePreviousLastName: HttpRequestBuilder =
    http("[GET] Change previous last name page")
      .get(shortformsSA1StartUrl + "/enter-previous-last-name/change/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Change Enter Previous Last Name URL = " + url); url
      }))
      .check(status.is(200))
      .check(css("input[name=csrfToken]", "value").saveAs("csrfToken"))

  def postChangePreviousLastName(previousLastName: String): HttpRequestBuilder = {
    val (day, month, year) = randomValidDate()
    http("[post] Change previous last name page")
      .post(shortformsSA1StartUrl + "/enter-previous-last-name/change/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Date of Birth Page URL = " + url); url
      }))
      .formParam("previousLastName", previousLastName)
      .formParam("lastNameChangeDate.day", day)
      .formParam("lastNameChangeDate.month", month)
      .formParam("lastNameChangeDate.year", year)
      .formParam("csrfToken", "#{csrfToken}")
      .check(status.is(303))
  }







  val getChangeDateOfBirth: HttpRequestBuilder =
    http("[GET] What is your date of birth Page")
      .get(shortformsSA1StartUrl + "/date-of-birth/change/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Change Date of Birth Page URL = " + url); url
      }))
      .check(status.is(200))
      .check(css("input[name=csrfToken]", "value").saveAs("csrfToken"))

  def postChangeDateOfBirth: HttpRequestBuilder = {
    val (day, month, year) = randomValidDate()
    http("[post] What is your date of birth Page")
      .post(shortformsSA1StartUrl + "/date-of-birth/change/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Change Date of Birth Page URL = " + url); url
      }))
      .formParam("dateOfBirth.day", day)
      .formParam("dateOfBirth.month", month)
      .formParam("dateOfBirth.year", year)
      .formParam("csrfToken", "#{csrfToken}")
      .check(status.is(303))
  }

  val getChangeContactDetails: HttpRequestBuilder =
    http("[GET] What are your contact details page")
      .get(shortformsSA1StartUrl + "/contact-details/change/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Change Contact Details Page URL = " + url); url
      }))
      .check(status.is(200))
      .check(css("input[name=csrfToken]", "value").saveAs("csrfToken"))

  def postChangeContactDetailsPage(email: String, phone: String): HttpRequestBuilder =
    http("[post] Change What are your contact details page")
      .post(shortformsSA1StartUrl + "/contact-details/change/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Change Contact Details Page URL = " + url); url
      }))
      .formParam("emailAddress", email)
      .formParam("phoneNumber", phone)
      .formParam("csrfToken", "#{csrfToken}")
      .check(status.is(303))

  val getChangeAddNinoPage: HttpRequestBuilder =
    http("[GET] Do you have a National Insurance number page")
      .get(shortformsSA1StartUrl + "/ni-number/change/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Change Add Nino Page URL = " + url); url
      }))
      .check(status.is(200))
      .check(css("input[name=csrfToken]", "value").saveAs("csrfToken"))

  def postChangeAddNinoPage(option: String): HttpRequestBuilder =
    http("[post] Do you have a National Insurance number page")
      .post(shortformsSA1StartUrl + "/ni-number/change/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Change Add Nino Page URL = " + url); url
      }))
      .formParam("value", option)
      .formParam("csrfToken", "#{csrfToken}")
      .check(status.is(303))

  val getChangeNationalInsturanceNumberPage: HttpRequestBuilder =
    http("[GET] What is your National Insurance number page")
      .get(shortformsSA1StartUrl + "/enter-ni-number/change/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Change Enter Nino Number Page URL = " + url); url
      }))
      .check(status.is(200))
      .check(css("input[name=csrfToken]", "value").saveAs("csrfToken"))

  def postChangeNationalInsturanceNumberPage(option: String): HttpRequestBuilder =
    http("[post] Do you have a National Insurance number page")
      .post(shortformsSA1StartUrl + "/enter-ni-number/change/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Change Enter Nino Number Page URL = " + url); url
      }))
      .formParam("value", option)
      .formParam("csrfToken", "#{csrfToken}")
      .check(status.is(303))

  val getChangeTaxReturnReasonsPage: HttpRequestBuilder =
    http("[GET] Why do you need to complete a tax return page")
      .get(shortformsSA1StartUrl + "/why-tax-return/change/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Change Tax Return Reasons Page URL = " + url); url
      }))
      .check(status.is(200))
      .check(css("input.govuk-checkboxes__input", "value").findAll.saveAs("checkboxValues"))
      .check(css("input[name=csrfToken]", "value").saveAs("csrfToken"))

  def postChangeTaxReturnReasonsPage(): HttpRequestBuilder =
    http("[POST] Why do you need to complete a tax return page")
      .post(shortformsSA1StartUrl + "/why-tax-return/#{journeyId}")
      .formParam("csrfToken", "#{csrfToken}")
      .formParamSeq(session =>
        session("checkboxValues").validate[Seq[String]].map(_.map(v => ("value[]", v)))
      )
      .check(status.is(303))
      .check(header("Location").transform(loc => {
        println("Change Tax Return Reasons Page URL = " + loc); loc
      }))

  val getChangeDateUntaxedIncomeDirectorPage: HttpRequestBuilder =
    http("[GET] Change Untaxed income as a director Page")
      .get(shortformsSA1StartUrl + "/date-untaxed-income-director/change/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Change Untaxed Income as a director URL = " + url); url
      }))
      .check(status.is(200))
      .check(css("input[name=csrfToken]", "value").saveAs("csrfToken"))

  def postChangeDateUntaxedIncomeDirectorPage: HttpRequestBuilder = {
    val (day, month, year) = randomValidDate()
    http("[post] Change Untaxed income as a director Page")
      .post(shortformsSA1StartUrl + "/date-untaxed-income-director/change/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Change Untaxed Income as a director URL = " + url); url
      }))
      .formParam("dateUntaxedIncomeDirector.day", day)
      .formParam("dateUntaxedIncomeDirector.month", month)
      .formParam("dateUntaxedIncomeDirector.year", year)
      .formParam("csrfToken", "#{csrfToken}")
      .check(status.is(303))
  }

  val getChangeDateLandPropertyPage: HttpRequestBuilder =
    http("[GET] Change Income from land and property in the UK Page")
      .get(shortformsSA1StartUrl + "/date-land-property-uk/change/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Change Income from land and property in the UK URL = " + url); url
      }))
      .check(status.is(200))
      .check(css("input[name=csrfToken]", "value").saveAs("csrfToken"))

  def postChangeDateLandProperty: HttpRequestBuilder = {
    val (day, month, year) = randomValidDate()
    http("[post] Change Income from land and property in the UK Page")
      .post(shortformsSA1StartUrl + "/date-land-property-uk/change/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Change Income from land and property in the UK URL = " + url); url
      }))
      .formParam("dateLandPropertyUk.day", day)
      .formParam("dateLandPropertyUk.month", month)
      .formParam("dateLandPropertyUk.year", year)
      .formParam("csrfToken", "#{csrfToken}")
      .check(status.is(303))
  }

  val getChangeDateTaxableForeignIncomePage: HttpRequestBuilder =
    http("[GET] Taxable foreign income Page")
      .get(shortformsSA1StartUrl + "/date-taxable-foreign-income/change/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Taxable foreign income URL = " + url); url
      }))
      .check(status.is(200))
      .check(css("input[name=csrfToken]", "value").saveAs("csrfToken"))

  def postChangeDateTaxableForeignIncomePage: HttpRequestBuilder = {
    val (day, month, year) = randomValidDate()
    http("[post] Taxable foreign income Page")
      .post(shortformsSA1StartUrl + "/date-taxable-foreign-income/change/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Taxable foreign income URL = " + url); url
      }))
      .formParam("value.day", day)
      .formParam("value.month", month)
      .formParam("value.year", year)
      .formParam("csrfToken", "#{csrfToken}")
      .check(status.is(303))
  }

  val getChangeDateTrustSettlementPage: HttpRequestBuilder =
    http("[GET] Income from a trust or settlement Page")
      .get(shortformsSA1StartUrl + "/date-trust-settlement/change/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Income from a trust or settlement URL = " + url); url
      }))
      .check(status.is(200))
      .check(css("input[name=csrfToken]", "value").saveAs("csrfToken"))

  def postChangeDateTrustSettlementPage: HttpRequestBuilder = {
    val (day, month, year) = randomValidDate()
    http("[post] Income from a trust or settlement Page")
      .post(shortformsSA1StartUrl + "/date-trust-settlement/change/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Income from a trust or settlement URL = " + url); url
      }))
      .formParam("trustSettlementDate.day", day)
      .formParam("trustSettlementDate.month", month)
      .formParam("trustSettlementDate.year", year)
      .formParam("csrfToken", "#{csrfToken}")
      .check(status.is(303))
  }

  val getChangeDateAnnualIncomePage: HttpRequestBuilder =
    http("[GET] Annual Income Page")
      .get(shortformsSA1StartUrl + "/date-annual-income/change/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Annual Income URL = " + url); url
      }))
      .check(status.is(200))
      .check(css("input[name=csrfToken]", "value").saveAs("csrfToken"))

  def postChangeDateAnnualIncomePage: HttpRequestBuilder = {
    val (day, month, year) = randomValidDate()
    http("[post] Annual Income Page")
      .post(shortformsSA1StartUrl + "/date-annual-income/change/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Annual Income URL = " + url); url
      }))
      .formParam("value.day", day)
      .formParam("value.month", month)
      .formParam("value.year", year)
      .formParam("csrfToken", "#{csrfToken}")
      .check(status.is(303))
  }

  val getChangeDateUntaxedIncomePayePage: HttpRequestBuilder =
    http("[GET] Untaxed income not collected via PAYE tax code Page")
      .get(shortformsSA1StartUrl + "/date-untaxed-income-paye/change/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Untaxed income not collected via PAYE tax code URL = " + url); url
      }))
      .check(status.is(200))
      .check(css("input[name=csrfToken]", "value").saveAs("csrfToken"))

  def postChangeDateUntaxedIncomePayePage: HttpRequestBuilder = {
    val (day, month, year) = randomValidDate()
    http("[post] Untaxed income not collected via PAYE tax code Page")
      .post(shortformsSA1StartUrl + "/date-untaxed-income-paye/change/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Untaxed income not collected via PAYE tax code URL = " + url); url
      }))
      .formParam("value.day", day)
      .formParam("value.month", month)
      .formParam("value.year", year)
      .formParam("csrfToken", "#{csrfToken}")
      .check(status.is(303))
  }

  val getChangeDateHighIncomeChildBenefitPage: HttpRequestBuilder =
    http("[GET] High Income Child Benefit Charge Page")
      .get(shortformsSA1StartUrl + "/date-high-income-child-benefit/change/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("High Income Child Benefit Charge URL = " + url); url
      }))
      .check(status.is(200))
      .check(css("input[name=csrfToken]", "value").saveAs("csrfToken"))

  def postChangeDateHighIncomeChildBenefit: HttpRequestBuilder = {
    val (day, month, year) = randomValidDate()
    http("[post] High Income Child Benefit Charge Page")
      .post(shortformsSA1StartUrl + "/date-high-income-child-benefit/change/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("High Income Child Benefit Charge URL = " + url); url
      }))
      .formParam("value.day", day)
      .formParam("value.month", month)
      .formParam("value.year", year)
      .formParam("csrfToken", "#{csrfToken}")
      .check(status.is(303))
  }

  val getChangeDateCapitalGainsTaxPage: HttpRequestBuilder =
    http("[GET] Capital Gains Tax Page")
      .get(shortformsSA1StartUrl + "/date-capital-gains-tax/change/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Capital Gains Tax URL = " + url); url
      }))
      .check(status.is(200))
      .check(css("input[name=csrfToken]", "value").saveAs("csrfToken"))

  def postChangeDateCapitalGainsTaxPage: HttpRequestBuilder = {
    val (day, month, year) = randomValidDate()
    http("[post] Capital Gains Tax Page")
      .post(shortformsSA1StartUrl + "/date-capital-gains-tax/change/#{journeyId}")
      .check(currentLocation.transform(url => {
        println("Capital Gains Tax URL = " + url); url
      }))
      .formParam("value.day", day)
      .formParam("value.month", month)
      .formParam("value.year", year)
      .formParam("csrfToken", "#{csrfToken}")
      .check(status.is(303))
  }



}