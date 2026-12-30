/*
 * ============================================================================
 * Copyright © 2002-2026 by Thomas Thrien.
 * All Rights Reserved.
 * ============================================================================
 * Licensed to the public under the agreements of the GNU Lesser General Public
 * License, version 3.0 (the "License"). You may obtain a copy of the License at
 *
 *      http://www.gnu.org/licenses/lgpl.html
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations
 * under the License.
 */

package org.tquadrat.foundation.testutil;

import static java.lang.String.format;
import static java.lang.System.err;
import static java.lang.System.getProperties;
import static java.lang.System.in;
import static java.lang.System.out;
import static java.lang.System.setErr;
import static java.lang.System.setIn;
import static java.lang.System.setOut;
import static java.lang.reflect.Modifier.isFinal;
import static java.lang.reflect.Modifier.isPrivate;
import static java.lang.reflect.Modifier.isStatic;
import static java.net.NetworkInterface.getNetworkInterfaces;
import static java.util.Arrays.asList;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;
import static java.util.Objects.requireNonNull;
import static java.util.stream.Collectors.joining;
import static org.apiguardian.api.API.Status.STABLE;
import static org.junit.jupiter.api.Assertions.fail;
import static org.tquadrat.foundation.testutil.TestUtils.EMPTY_STRING;
import static org.tquadrat.foundation.testutil.TestUtils.getLiveThreads;
import static org.tquadrat.foundation.testutil.TestUtils.isAssertionOn;

import java.io.InputStream;
import java.io.PrintStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.SocketException;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Locale;
import java.util.Properties;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicBoolean;

import org.apiguardian.api.API;
import org.easymock.EasyMockSupport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

/**
 *  <p>{@summary A base class for JUnit test classes.}</p>
 *
 *  @author Thomas Thrien - thomas.thrien@tquadrat.org
 *  @version $Id: TestBaseClass.java 1258 2026-06-04 18:33:06Z tquadrat $
 *  @since 0.0.5
 *
 *  @UMLGraph.link
 */
@SuppressWarnings( {"AbstractClassWithoutAbstractMethods", "UseOfSystemOutOrSystemErr", "AbstractClassExtendsConcreteClass"} )
@API( status = STABLE, since = "0.0.5" )
public abstract class TestBaseClass extends EasyMockSupport
{
        /*-----------*\
    ====** Constants **========================================================
        \*-----------*/
    /**
     *  {@summary The message for an exception that was not thrown: {@value}.}
     *
     *  @deprecated No longer used when {@code assertThrows()} is used for the
     *      tests regarding the exceptions.
     */
    @Deprecated( since = "0.25.18", forRemoval = true )
    @SuppressWarnings( "ConstantDeclaredInAbstractClass" )
    public static final String MSG_ExceptionNotThrown = "Expected Exception '%s' was not thrown";

    /**
     *  The message for an unexpected exception that was thrown: {@value}.
     *
     *  @deprecated No longer used when {@code assertThrows()} is used for the
     *      tests regarding the exceptions.
     */
    @Deprecated( since = "0.25.18", forRemoval = true )
    @SuppressWarnings( "ConstantDeclaredInAbstractClass" )
    public static final String MSG_ExceptionThrown = "Unexpected Exception '%s' was thrown";

    /**
     *  The message that another than the expected exception was thrown: {@value}.
     *
     *  @deprecated No longer used when {@code assertThrows()} is used for the
     *      tests regarding the exceptions.
     */
    @Deprecated( since = "0.25.18", forRemoval = true )
    @SuppressWarnings( "ConstantDeclaredInAbstractClass" )
    public static final String MSG_WrongExceptionThrown = "Wrong Exception type; caught '%2$s' but '%1$s' was expected";

        /*------------*\
    ====** Attributes **=======================================================
        \*------------*/
    /**
     *  <p>{@summary The default error output stream.}</p>
     */
    private PrintStream m_DefaultErrorStream;

    /**
     *  <p>{@summary The default input stream.}</p>
     */
    private InputStream m_DefaultInputStream;

    /**
     *  <p>{@summary The default
     *  {@link Locale}.}</p>
     */
    private Locale m_DefaultLocale;

    /**
     *  <p>{@summary The default output stream.}</p>
     */
    private PrintStream m_DefaultOutputStream;

    /**
     *  <p>{@summary The default
     *  {@link TimeZone}.}</p>
     */
    @SuppressWarnings( "UseOfObsoleteDateTimeApi" )
    private TimeZone m_DefaultTimeZone;

    /**
     *  <p>{@summary The default
     *  {@link ZoneId}.}</p>
     */
    @SuppressWarnings( {"FieldCanBeLocal", "unused"} )
    private ZoneId m_DefaultZoneId;

    /**
     *  <p>{@summary Threads that are alive before the test is started.}</p>
     */
    private Collection<Thread> m_LiveThreadsBeforeSetup = null;

    /**
     *  <p>{@summary Flag that controls whether the test regarding additional
     *  threads will be performed or not.}</p>
     *
     *  @see #assertThatThereAreNoMoreLiveThreadsThanBeforeSetup()
     */
    private boolean m_SkipThreadTest = false;

    /**
     *  <p>{@summary The system properties.}</p>
     */
    @SuppressWarnings( {"StaticCollection", "StaticVariableMayNotBeInitialized"} )
    private static Properties m_SystemProperties;

        /*--------------*\
    ====** Constructors **=====================================================
        \*--------------*/
    /**
     *  <p>{@summary {@constructor}}</p>
     */
    protected TestBaseClass()
    {
        //  Just exists!
    }   //  TestBaseClass()

        /*---------*\
    ====** Methods **==========================================================
        \*---------*/
    /**
     *  <p>{@summary As the name of the method indicates, it asserts that the
     *  JDK assertions are enabled.}</p>
     *  <p>The method uses
     *  {@link TestUtils#isAssertionOn()} to check whether JDK assertion is
     *  currently activated, meaning that the program was started with the
     *  command line flags {@code -ea} or {@code -enableassertions}.</p>
     *  <p>Unfortunately, it is possible to activate assertions for some
     *  selected packages only (and {@code org.tquadrat.test} may not be
     *  amongst these), or {@code org.tquadrat.test} is explicitly disabled
     *  with {@code -da} or {@code -disableassertions} (or – most mean! –
     *  assertions are <i>only</i> activated for {@code org.tquadrat.test})}.
     *  Therefore, the outcome of this method will not guarantee for one
     *  hundred per cent that assertion are always thrown where necessary.</p>
     *
     *  @see TestUtils#isAssertionOn()
     */
    @BeforeAll
    protected static final void assertThatJDKAssertionAreEnabled()
    {
        if( !isAssertionOn() )
        {
            fail( "JDK Assertions are not enabled" );
        }
    }   //  assertThatJDKAssertionAreEnabled()

    /**
     *  <p>{@summary As the name of the method indicates, it asserts that the
     *  system properties were not modified.}</p>
     */
    @AfterEach
    @SuppressWarnings( {"static-method", "NewMethodNamingConvention"} )
    protected final void assertThatSystemPropertiesWereNotChanged()
    {
        @SuppressWarnings( "AccessOfSystemProperties" )
        final var currentProperties = getProperties();
        final Collection<String> names = new HashSet<>( currentProperties.stringPropertyNames() );
        if( currentProperties.size() < m_SystemProperties.size() )
        {
            final Collection<String> storedNames = new HashSet<>( m_SystemProperties.stringPropertyNames() );
            storedNames.removeAll( names );
            fail( format( "System Property '%s' was removed", String.join( ", ", storedNames ) ) );
        }

        String value;
        for( final var name : names )
        {
            value = currentProperties.getProperty( name );
            if( nonNull( value) )
            {
                if( !value.equals( m_SystemProperties.getProperty( name ) ) )
                {
                    fail( format( "System Property '%s' was changed", name ) );
                }
            }
            else
            {
                if( nonNull( m_SystemProperties.getProperty( name ) ) )
                {
                    fail( format( "System Property '%s' was added", name ) );
                }
            }
        }
    }   //  assertThatSystemPropertiesWereNotChanged()

    /**
     *  <p>{@summary As the name of the method indicates, it asserts that there
     *  are no more living threads than there had been before setup.}</p>
     */
    @SuppressWarnings( "NewMethodNamingConvention" )
    @AfterEach
    protected final void assertThatThereAreNoMoreLiveThreadsThanBeforeSetup()
    {
        if( !m_SkipThreadTest )
        {
            if( isNull( m_LiveThreadsBeforeSetup ) )
            {
                fail( "'obtainLiveThreads()' was not executed" );
            }

            final Collection<Thread> liveThreads = new HashSet<>( getLiveThreads() );
            liveThreads.removeAll( m_LiveThreadsBeforeSetup );
            if( !liveThreads.isEmpty() )
            {
                final var failed = new AtomicBoolean( false );
                @SuppressWarnings( "OverlyLongLambda" )
                final var message = liveThreads.stream()
                    .filter( Thread::isAlive )
                    .map( t ->
                    {
                        failed.set( true );
                        final var buffer = new StringBuilder( t.getName() )
                            .append( " (" )
                            .append( t.threadId() );
                        if( t.isDaemon() )
                        {
                            buffer.append( "/DAEMON" );
                        }
                        buffer.append( ")" );
                        return buffer.toString();
                    } )
                    .collect( joining( ", ", "Detected unexpected living threads after test: ", EMPTY_STRING ) );
                if( failed.get() ) fail( message );
            }
        }
    }   //  assertThatThereAreNoMoreLiveThreadsThanBeforeSetup()

    /**
     *  <p>{@summary Returns the default error stream.}</p>
     *
     *  @return The default error stream.
     */
    protected final PrintStream getDefaultErrorStream() { return m_DefaultErrorStream; }

    /**
     *  <p>{@summary Returns the default output stream.}</p>
     *
     *  @return The default output stream.
     */
    protected final PrintStream getDefaultOutputStream() { return m_DefaultOutputStream; }

    /**
     *  <p>{@summary Checks whether the machine, that runs the current test,
     *  has network configured.}</p>
     *
     *  @return {@true} if the current machine has a network configured,
     *      {@false} otherwise.
     */
    @SuppressWarnings( "static-method" )
    protected final boolean hasNetwork()
    {
        var retValue = true;
        try
        {
            retValue = getNetworkInterfaces().hasMoreElements();
        }
        catch( final SocketException ignored )
        {
            retValue = false;
        }

        //---* Done *----------------------------------------------------------
        return retValue;
    }   //  hasNetwork()

    /**
     *  <p>{@summary References to all currently running threads will be
     *  stored.}</p>
     *
     *  @see #m_LiveThreadsBeforeSetup
     *  @see #assertThatThereAreNoMoreLiveThreadsThanBeforeSetup()
     */
    @BeforeEach
    protected final void obtainLiveThreads()
    {
        m_LiveThreadsBeforeSetup = getLiveThreads();
    }   //  obtainLiveThreads()

    /**
     *  <p>{@summary Resets the default settings for
     *  {@link Locale},
     *  {@link java.util.TimeZone},
     *  and
     *  {@link java.time.ZoneId}.}</p>
     *
     *  @see Locale#setDefault(Locale)
     *  @see TimeZone#setDefault(TimeZone)
     *  @see ZoneId#systemDefault()
     */
    @SuppressWarnings( "UseOfObsoleteDateTimeApi" )
    @BeforeEach
    protected final void resetDefaultSettings()
    {
        Locale.setDefault( m_DefaultLocale );
        TimeZone.setDefault( m_DefaultTimeZone );
    }   //  resetDefaultSettings()

    /**
     *  <p>{@summary Resets the default streams.}</p>
     */
    @AfterEach
    protected final void resetDefaultStreams()
    {
        setErr( m_DefaultErrorStream );
        setIn( m_DefaultInputStream );
        setOut( m_DefaultOutputStream );
    }   //  resetDefaultStreams()

    /**
     *  <p>{@summary Resets the thread test flag.}</p>
     */
    @BeforeEach
    protected final void resetSkipThreadTest() { m_SkipThreadTest = false; }

    /**
     *  <p>{@summary Saves the default settings for
     *  {@link Locale},
     *  {@link java.util.TimeZone},
     *  and
     *  {@link java.time.ZoneId}.}</p>
     *
     *  @see Locale#getDefault()
     *  @see TimeZone#getDefault()
     *  @see ZoneId#systemDefault()
     */
    @SuppressWarnings( "UseOfObsoleteDateTimeApi" )
    @BeforeEach
    protected final void saveDefaultSettings()
    {
        m_DefaultLocale = Locale.getDefault();
        m_DefaultTimeZone = TimeZone.getDefault();
        m_DefaultZoneId = ZoneId.systemDefault();
    }   //  saveDefaultSettings()

    /**
     *  <p>{@summary Saves the default streams.}</p>
     */
    @BeforeEach
    protected final void saveDefaultStreams()
    {
        m_DefaultErrorStream = err;
        m_DefaultInputStream = in;
        m_DefaultOutputStream = out;
    }   //  saveDefaultStreams()

    /**
     *  <p>{@summary Sets the thread test flag to {@true}, disabling that
     *  test.}</p>
     */
    public final void skipThreadTest() { m_SkipThreadTest = true; }

    /**
     *  <p>{@summary Keep the
     *  {@linkplain System#getProperties() system properties}.}</p>
     */
    @BeforeAll
    protected static void storeSystemProperties()
    {
        //noinspection AccessOfSystemProperties
        m_SystemProperties = new Properties( getProperties() );
    }   //  storeSystemProperties()

    /**
     *  <p>{@summary Translates the escape sequences in a String.} Refer to
     *  {@link String#translateEscapes()}
     *  for the details.</p>
     *  <p>Use this method to convert the input from CSV files or alike.</p>
     *
     *  @param  input   The input String; can be {@null}.
     *  @return The processed String; will be {@null} if the input was
     *      already {@null}.
     *
     *  @since 0.1.0
     */
    @SuppressWarnings( "static-method" )
    protected final String translateEscapes( final CharSequence input )
    {
        final var retValue = isNull( input ) ? null : input.toString().translateEscapes();

        //---* Done *----------------------------------------------------------
        return retValue;
    }   //  translateEscapes()

    /**
     *  <p>{@summary Validates whether a class is really a static class.}</p>
     *  <p>A class is <i>static</i> when it has the following
     *  characteristics:</p>
     *  <ul>
     *      <li>The class is final.</li>
     *      <li>All methods are static.</li>
     *      <li>Only the default constructor may exist, this has to be private,
     *      and it has to throw an
     *      {@link Error}
     *      on invocation.</li>
     *  </ul>
     *  <p>If a test fails, the result is written to
     *  {@link System#out}.</p>
     *  <p>The method will not check for the {@code &#64;UtilityClass}
     *  annotation as this has only the retention level {@code SOURCE}.</p>
     *
     *  @param  candidate   The class to inspect.
     *  @return {@true} if the class is in fact static, {@false}
     *      otherwise.
     */
    @SuppressWarnings( {"ProhibitedExceptionThrown", "RedundantStreamOptionalCall", "OverlyComplexMethod", "BooleanMethodNameMustStartWithQuestion"} )
    protected final boolean validateAsStaticClass( final Class<?> candidate )
    {
        skipThreadTest();

        //---* The class must be final *---------------------------------------
        var retValue = isFinal( requireNonNull( candidate, "candidate must not be null" ).getModifiers() );
        if( !retValue )
        {
            out.printf( "Class '%s' is not final\n", candidate.getName() );
        }

        //---* All methods must be static *------------------------------------
        final Collection<Method> methods = new ArrayList<>( asList( candidate.getMethods() ) );
        methods.addAll( asList( candidate.getDeclaredMethods() ) );
        //noinspection SimplifyStreamApiCallChains
        retValue = retValue && !methods.stream()
            //---* Eliminate all methods from Object *-------------------------
            .filter( method -> !method.getDeclaringClass().equals( Object.class ) )
            //---* Eliminate all static methods *------------------------------
            .filter( method -> !isStatic( method.getModifiers() ) )
            //---* Map the remaining methods to their names *------------------
            .map( Method::toString )
            //---* Eliminate duplicates *--------------------------------------
            .distinct()
            //---* Print all remaining methods *-------------------------------
            .peek( method -> out.printf( "Method '%2$s' of class '%1$s' is not static\n", candidate.getName(), method ) )
            /*
             * This was just added to avoid a shortcut; otherwise, only the
             * first offending method would be printed.
             */
            .sorted()
            //---* Any entry will match - if any at all *----------------------
            .anyMatch( _ -> true );

        //---* No public or protected constructors are allowed *---------------
        var constructors = candidate.getConstructors();
        if( constructors.length > 0 )
        {
            retValue = false;
            out.printf( "Class '%s' has public constructor\n", candidate.getName() );
        }

        //---* Only one private constructor is allowed *-----------------------
        constructors = candidate.getDeclaredConstructors();
        if( constructors.length != 1 )
        {
            retValue = false;
            out.printf( "Class '%s' defines more than one constructor\n", candidate.getName() );
        }

        /*
         * This one and only constructor has to be the default constructor.
         */
        final var constructor = constructors [0];
        if( constructor.getParameterTypes().length != 0 )
        {
            retValue = false;
            out.printf( "Constructor of class '%s' is not the default constructor\n", candidate.getName() );
        }

        //---* The default constructor has to be private *---------------------
        if( !isPrivate( constructor.getModifiers() ) )
        {
            retValue = false;
            out.printf( "Constructor of class '%s' is not private\n", candidate.getName() );
        }

        /*
         * The constructor has to throw an Error (in fact, a
         * PrivateConstructorForStaticClassCalledError).
         */
        if( retValue )
        {
            final var message = "Constructor of class '%s' does not throw a PrivateConstructorForStaticClassCalledError\n";

            /*
             * To avoid exceptions, this part of the test will be executed
             * only when the one and only constructor is the default
             * constructor - meaning the return value is still true.
             */
            constructor.setAccessible( true );
            try
            {
                constructor.newInstance();
                retValue = false;
                out.printf( message, candidate.getName() );
            }
            catch( final InvocationTargetException e )
            {
                final var throwable = e.getCause();
                if( isNull( throwable ) || !throwable.getClass().getName().endsWith( "PrivateConstructorForStaticClassCalledError" ) )
                {
                    retValue = false;
                    out.printf( message, candidate.getName() );
                }
            }
            catch( final InstantiationException | IllegalAccessException | IllegalArgumentException e )
            {
                throw new RuntimeException( format( "Instantiation of class '%s' failed", candidate.getName() ), e );
            }
        }

        //---* Done *----------------------------------------------------------
        return retValue;
    }   //  validateAsStaticClass()
}
//  class TestBaseClass

/*
 *  End of File
 */